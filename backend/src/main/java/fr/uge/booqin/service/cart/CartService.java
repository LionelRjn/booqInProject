package fr.uge.booqin.service.cart;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.book.PaymentType;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.cart.Cart;
import fr.uge.booqin.hibernate.entity.cart.ReservationStrategy;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.observer.CartNotificationObserver;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.book.ShippingLabelRepository;
import fr.uge.booqin.repository.cart.CartRepository;
import fr.uge.booqin.repository.cart.PaymentRecordRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.book.LoanStatusService;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.book.WaitingListService;
import lombok.AllArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/// <summary>
/// The `CartService` class is a service layer component responsible for managing
/// operations related to user shopping carts.
/// </summary>
@Service
@AllArgsConstructor()
public class CartService {
    private final CartRepository cartRepository;
    private final ReservationService reservationService;
    private final UserRepository userRepository;
    private final LoanableBookRepository loanableBookRepository;
    private final LoanableBookService loanableBookService;
    private final LoanRepository loanRepository;
    private final ShippingLabelRepository shippingLabelRepository;
    private final CartNotificationObserver cartNotificationObserver;
    private final PaymentRecordRepository paymentRecordRepository;
    private final WaitingListService waitingListService;
    private final LoanStatusService loanStatusService;


    @Scheduled(cron = "0 0 0 * * *")
    public void dailyShippingStatusCheck() {
        loanStatusService.checkShippingStatusDuration();
        loanStatusService.checkLoanedStatusDuration();
    }

    /// <summary>
    /// Adds a book to the cart of a specific user. If the cart does not exist, it creates a new one.
    /// Also creates a reservation for the book to prevent it from being reserved by others.
    /// </summary>
    /// <param name="username">The username of the user. Must not be null.</param>
    /// <param name="bookId">The ID of the book to add to the cart. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    /// <exception cref="BookNotFoundException">Thrown if no book is found with the provided ID.</exception>
    /// <exception cref="IllegalArgumentException">Thrown if no loanable books are available for the specified book.</exception>
    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class)
    @Transactional
    public Cart addBookToUserCart(String username, Long bookId, ReservationStrategy strategy) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(bookId);
        var cart = getUserCart(username);
        var reservation = reservationService.createReservationForBook(bookId, cart.getOwner(), strategy);
        cart.getItems().add(reservation.getBook());
        return cartRepository.save(cart);
    }

    /// <summary>
    /// Removes an Item from the cart of a specific user. If the cart does not exist, it creates a new one.
    /// </summary>
    /// <param name="username">The username of the user. Must not be null.</param>
    /// <param name="itemId">The ID of the item to remove from the cart. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    /// <exception cref="BookNotFoundException">Thrown if no item is found with the provided ID.</exception>
    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class)
    @Transactional
    public Cart removeBookFromUserCart(String username, Long itemId) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(itemId);
        var cart = getUserCart(username);
        var loanableBook = loanableBookRepository.findById(itemId).orElseThrow(() -> new IllegalArgumentException("No Item found with id " + itemId));
        reservationService.deleteReservationForLoanableBook(loanableBook);
        waitingListService.resetHasBeenNotifiedIfPresent(loanableBook.getBook().getId(), username);
        cart.getItems().remove(loanableBook);
        return cartRepository.save(cart);
    }

    /// <summary>
    /// Clears all books from the cart of a specific user. Clears all the reservations associated with the items aswell.
    /// </summary>
    /// <param name="username">The username of the user. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class)
    @Transactional
    public Cart clearUserCart(String username) {
        Objects.requireNonNull(username);
        var cart = getUserCart(username);
        for (var item: cart.getItems()) {
            reservationService.deleteReservationForLoanableBook(item);
        }
        cart.getItems().clear();
        return cartRepository.save(cart);
    }

    /// <summary>
    /// Retrieve the cart of a specific user. If the cart does not exist, it creates a new one.
    /// </summary>
    /// <param name="username">The username of the user. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    @Transactional
    public Cart getUserCart(String username) {
        Objects.requireNonNull(username);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        var cart = cartRepository.findOwnerCart(user.getId());
        if (cart.isPresent()) {
            return cart.get();
        }
        var newCart = new Cart(user);
        cartRepository.save(newCart);
        return newCart;
    }

    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class)
    @Transactional
    public boolean validateUserCart(String username) {
        Objects.requireNonNull(username);
        var cart = getUserCart(username);
        var validatedItems = validateCartItems(cart);
        if (validatedItems.size() != cart.getItems().size()) {
            clearUserCart(username); // couldn't validate cart so clear it so user doesn't have to manually delete cart items
            return false;
        }
        markItemsAsShippingAndRegisterLoan(cart.getOwner(), validatedItems);
        clearUserCart(username);
        clearUserWaitingLists(validatedItems, username);
        return true;
    }

    private void markItemsAsShippingAndRegisterLoan(User borrower, List<LoanableBook> validatedItems) {
        var itemsByUser = validatedItems.stream().collect(Collectors.groupingBy(LoanableBook::getOwner));
        itemsByUser.forEach((owner, books) -> {
           books.forEach(loanableBook  -> cartNotificationObserver.onBooksRented(borrower,owner,loanableBook.getBook()));
           var label = createShippingLabel(borrower, owner);
           books.forEach(loanableBook ->  {
               var loan = registerItemLoan(borrower, loanableBook, label);
               markItemAsShipping(loan, loanableBook);
           });
        });
    }

    private ShippingLabel createShippingLabel(User recipient, User lender) {
        return shippingLabelRepository.save(new ShippingLabel(lender, recipient));
    }

    private Loan registerItemLoan(User user, LoanableBook loanableBook, ShippingLabel label) {
        var itemLoan = new Loan(loanableBook.getOwner(), user, loanableBook.getBook(), PaymentType.CREDIT_CARD, label);
        return loanRepository.save(itemLoan);
    }

    private void markItemAsShipping(Loan loan, LoanableBook loanableBook) {
        // we are still in a transaction (validateUserCart)
        loanableBook.setStatus(LoanableBook.Status.SHIPPING);
        loanableBook.setStateChangeDateTime(Instant.now());
        loanableBook.setCurrentLoan(loan);
        loanableBookRepository.save(loanableBook);
    }

    private List<LoanableBook> validateCartItems(Cart cart) {
        var validatedItems = new ArrayList<LoanableBook>();
        for (var item : cart.getItems()) {
            if (!validateCartItem(item, cart.getOwner())) {
                loanableBookService.findBestLoanableBookCandidate(cart.getOwner(), item.getBook().getId()).ifPresent(validatedItems::add);
            } else {
                validatedItems.add(item);
            }
        }
        return validatedItems;
    }

    private boolean validateCartItem(LoanableBook item, User user) {
        return item.isLoanable() && reservationService.isLoanableBookAvailableForUser(item, user);
    }

    private void clearUserWaitingLists(List<LoanableBook> items, String userName) {
        items.forEach(item -> {
            waitingListService.unregisterWaitingList(item.getBook().getId(), userName);
        });
    }
}