package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.cart.ReservationStrategy;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.book.LoanRequestDTO;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.book.WaitingListService;
import fr.uge.booqin.service.cart.CartService;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.RoleUtils;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import fr.uge.booqin.service.vote.BookCommentVoteService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.comment.BookCommentService;
import fr.uge.booqin.service.vote.BookVoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

/// Spring controller to manage the book details.
///
/// ## Endpoints
///
/// - `GET /books/{id}` : Retrieves book details by book identifier.
/// - `GET /recently-added` : Retrieves books that were inserted into the database in the last 30 days.
/// - `POST /admin/remove-book/{id}`: Removes a book with the specified ID.
/// - `POST /books/lend/{id}`: Registers a book as loanable for the authenticated user.
@Controller
@AllArgsConstructor
public class BookController {
    private final BookService bookService;
    private final AuthorService authorService;
    private final MessageSource messageSource;
    private final UserService  userService;
    private final BookFollowService bookFollowService;
    private final LoanableBookService loanableBookService;
    private final BookVoteService bookVoteService;
    private final BookCommentService bookCommentService;
    private final BookCommentVoteService bookCommentVoteService;
    private final WaitingListService waitingListService;
    private final CartService cartService;

    /// Retrieves a book by its identifier and puts its details into a model.
    ///
    /// @param id The identifier of the book to be retrieved.
    /// @param model The model used to store attributes for rendering the view.
    /// @param principal The currently authenticated user.
    /// @return The view `book/book-details` filled with book information.
    /// @throws ResponseStatusException if the book doesn't exist.
    @GetMapping("/books/{id}")
    public String getBook(@PathVariable long id, Principal principal, Model model) {
        if (principal != null) {
            var bookDetails = bookService.getBookDetails(principal.getName(), id);
            model.addAttribute("book", bookDetails);
            model.addAttribute("authorCollectionId", authorService.findAuthorCollectionId(bookDetails.author().name()).orElseThrow());
            model.addAttribute("isAdmin", RoleUtils.isAdmin(principal));
            var comments = bookCommentService.getCommentsForBook(id);
            model.addAttribute("comments", comments);
            var user = userService.findByUsername(principal.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            boolean isFollowing = bookFollowService.isFollowing(user, bookDetails.id());
            model.addAttribute("isFollowing", isFollowing);
            model.addAttribute("followText", isFollowing ? "Se désabonner" : "S'abonner");
            model.addAttribute("loanRequest", LoanRequestDTO.DEFAULT_QUANTITY);
            model.addAttribute("registeredWaitingList", waitingListService.isUserRegistered(id, principal.getName()));
            // get the logged-in user's votes (book + comments) (if authenticated)
            model.addAttribute("userVote", bookVoteService.getUserVote(principal.getName(), bookDetails.id()).orElse(null));
            model.addAttribute("userVoteMap", bookCommentVoteService.getUserVotesForComments(principal.getName(), comments));
            return "book/book-details";
        }
        var book = bookService.findByIdFetchCategoriesAndAuthor(id).orElseThrow(() -> new BookNotFoundException(id));
        model.addAttribute("book", BookDetailsDTO.from(book, 0, false));
        model.addAttribute("authorCollectionId", authorService.findAuthorCollectionId(book.getAuthor().getName()).orElseThrow());
        model.addAttribute("isFollowing", false);
        model.addAttribute("followText","S'abonner");
        model.addAttribute("userVote", null);
        model.addAttribute("userVoteMap", null);
        return "book/book-details";
    }

    /// Retrieves and displays the collection of books added in the last 30 days.
    ///
    /// @param model The model used to store attributes for rendering the view.
    /// @return The view `collection/collection-details` displaying the recently added books.
    @GetMapping("/recently-added")
    public String getRecentlyAddedBooks(Model model) {
        var books = bookService.findAllInsertedInLast30Days();
        var collectionTitle = messageSource.getMessage("home.navbar.button.recentlyAdded", null, LocaleContextHolder.getLocale());
        var collection = new BookCollection(collectionTitle, true, null, books);
        model.addAttribute("collection", collection);
        model.addAttribute("editable", false);
        return "collection/collection-details";
    }


    /// Deletes a book by its ID and redirects to the home page.
    ///
    /// ## Warning ⚠
    /// - The method uses `POST` instead of `DELETE` because some front-end frameworks (e.g., Thymeleaf forms)
    ///   do not support `DELETE` natively.
    ///
    /// @param id The ID of the book to remove.
    /// @return The `"home"` view.
    /// @throws ResponseStatusException If the book is not found.
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/remove-book/{id}") // Request method 'DELETE' is not supported
    public String removeBook(@PathVariable long id) {
        if (!bookService.removeBook(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "book.get.notFound");
        }
        return "redirect:/home";
    }

    /// Adds a book to the user's loanable collection.
    ///
    /// @param id The ID of the book to lend.
    /// @param loanRequest The validated DTO containing loan request details.
    /// @param principal The currently authenticated user.
    /// @param result The binding result containing validation errors.
    /// @param model The model for view rendering.
    /// @return A redirect to `"my-collections/to-lend"` on success, otherwise reloads the book details page.
    @PostMapping("/books/lend/{id}")
    public String addLoanableBook(
            @PathVariable long id,
            @Valid @ModelAttribute("loanRequest") LoanRequestDTO loanRequest,
            Principal principal,
            BindingResult result,
            Model model) {
        /* the BindingResult doesn't work with int for some reason, it keeps throwing an exceptions :
        org.springframework.web.bind.MethodArgumentNotValidException: Validation failed for argument [...]
        and
        org.springframework.web.HttpRequestMethodNotSupportedException: Request method 'POST' is not supported
         */
        if (result.hasErrors()) {
            model.addAttribute("loanRequest", loanRequest);
            return "book/book-details";
        }
        var loanableBooks = loanableBookService.registerLoanableBookForUser(principal.getName(), id, loanRequest.quantity());
        var reservations = waitingListService.registerBooksToWaitingList(id, loanableBooks.size());
        reservations.forEach(reservation -> {
            cartService.addBookToUserCart(reservation.userName(), reservation.bookId(), ReservationStrategy.WAITING_LIST);
        });
        return "redirect:/my-collections/to-lend";
    }
}
