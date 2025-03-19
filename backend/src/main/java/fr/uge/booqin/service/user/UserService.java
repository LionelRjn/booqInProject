package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.observer.CollectionNotificationObserver;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.ShippingLabelRepository;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/// <summary>
/// The `UserService` class provides business logic for user-related operations,
/// including user registration, authentication, validation, and collection management.
/// It interacts with the `UserRepository` and `BookRepository` to perform database operations.
/// </summary>
@AllArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserValidationService userValidationService;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final ShippingLabelRepository shippingLabelRepository;
    private final CollectionNotificationObserver collectionObserver;

    /// <summary>
    /// Registers a new user in the system.
    /// The user's password is encoded before being saved, and a default USER authority is assigned.
    /// </summary>
    /// <exception cref="NullPointerException">Thrown if the user is null.</exception>
    @Transactional
    public void registerUser(User user) {
        Objects.requireNonNull(user);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        // liked collection
        var likedCollection = new BookCollection("Liked", false, null, new HashSet<>());
        likedCollection.setOwner(user);
        user.setLikedCollection(likedCollection);
        user = userRepository.save(user);
        userValidationService.registerValidation(user);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        //System.out.println("Authenticated user: " + authentication.getPrincipal());
        //System.out.println("a \n a \n a \n a");
    }

    /// <summary>
    /// Checks the authentication status of the current user.
    /// Prints the username of the authenticated user, if any.
    /// </summary>
    public void checkAuthenticationStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            System.out.println("Connected user: " + authentication.getName());
        } else {
            System.out.println("No authenticated user.");
        }
    }

    @Transactional
    public void removeUnvalidatedUsers() {
        Instant now = Instant.now();
        List<UserValidation> expiredValidations = userValidationService.findExpiredValidations(now);

        for (UserValidation validation : expiredValidations) {
            User user = validation.getUser();
            userValidationService.deleteValidation(validation);
            userRepository.delete(user);
        }
    }

    /// <summary>
    /// Authenticates a user by verifying the provided username and password.
    /// </summary>
    /// <returns>
    /// {@code true} if the username and password match a registered user, otherwise {@code false}.
    /// </returns>
    /// <exception cref="NullPointerException">Thrown if the username or password is null.</exception>
    public boolean authenticate(String username, String password) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(password);
        return findByUsername(username)
                .map(user -> passwordEncoder.matches(password, user.getPassword()))
                .orElse(false);
    }

    /// <summary>
    /// Finds a user by their username.
    /// </summary>
    /// <returns>
    /// An {@code Optional<User>} containing the user if found, otherwise empty.
    /// </returns>
    /// <exception cref="NullPointerException">Thrown if the username is null.</exception>
    /**
     * Finds a user by username.
     *
     * @param username The username to search for.
     * @return An {@code Optional<User>} containing the user if found, otherwise empty.
     * @throws NullPointerException if the username is null.
     */
    @Transactional
    public Optional<User> findByUsername(String username) {
        Objects.requireNonNull(username);
        return userRepository.findByUsername(username);
    }

    @Transactional
    public Optional<User> findByUsernameWithCollection(String username) {
        Objects.requireNonNull(username);
        return userRepository.findByUsernameWithCollection(username);
    }

    /// <summary>
    /// Finds a user by their email.
    /// </summary>
    /// <returns>
    /// An {@code Optional<User>} containing the user if found, otherwise empty.
    /// </returns>
    /// <exception cref="NullPointerException">Thrown if the email is null.</exception>
    /**
     * Finds a user by email.
     *
     * @param email The email to search for.
     * @return An {@code Optional<User>} containing the user if found, otherwise empty.
     * @throws NullPointerException if the email is null.
     */
    @Transactional
    public Optional<User> findByMail(String email) {
        Objects.requireNonNull(email);
        return userRepository.findByEmail(email);
    }

    /// <summary>
    /// Validates a user based on a validation code.
    /// </summary>
    /// <returns>
    /// {@code true} if the validation is successful, otherwise {@code false}.
    /// </returns>
    /// <exception cref="NullPointerException">Thrown if the validation code is null.</exception>
    @Transactional
    public boolean userValidations(String validationCode) {
        Objects.requireNonNull(validationCode);

        var validation = userValidationService.findByCode(validationCode).orElse(null);
        if (validation == null || Instant.now().isAfter(validation.getExpired())) {
            return false;
        }

        var userToValid = findByUsername(validation.getUser().getUsername()).orElse(null);
        if (userToValid == null) {
            return false;
        }

        userToValid.setActive(true);
        userRepository.save(userToValid);
        return true;
    }

    /// <summary>
    /// Searches for users based on the provided search criteria.
    /// </summary>
    public List<User> search(Search search) {
        return switch (search.criteria()) {
            case ALL, USERS -> userRepository.findByUsernameContainingIgnoreCase(search.content());
            case CATEGORIES, COLLECTIONS, BOOKS, AUTHORS -> List.of();
        };
    }

    /// <summary>
    /// Adds a collection to a user's list of collections.
    /// </summary>
    /// <exception cref="NullPointerException">Thrown if the username or collection is null.</exception>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    @Transactional
    public void addCollectionToUser(String username, BookCollection collection){
        Objects.requireNonNull(username);
        Objects.requireNonNull(collection);
        var user = userRepository.findByUsernameFetchCollections(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user with username : " + username));

        user.getCollections().add(collection);
        collection.setUser(user);
        collectionObserver.onCollectionCreated(collection.getId(), user.getId());
        userRepository.save(user);
    }

    /// <summary>
    /// Creates a smart collection for a user based on the provided criteria.
    /// </summary>
    /// <returns>
    /// The created smart collection.
    /// </returns>
    /// <exception cref="NullPointerException">Thrown if the username or criteria is null.</exception>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    /// <exception cref="EmptySearchException">Thrown if no books match the search criteria.</exception>
    @Transactional
    public BookCollection createSmartCollection(String username, SmartCollectionCriteria criteria) throws EmptySearchException {
        Objects.requireNonNull(username);
        Objects.requireNonNull(criteria);
        var user = userRepository.findByUsernameFetchCollections(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user with username : " + username));
        var collection = new BookCollection();
        var booksResult = bookRepository.findByAdvancedSearch(criteria.title(), criteria.authorName(), criteria.publisher(), criteria.category(), criteria.publishedBefore(), criteria.publishedAfter());
        if (booksResult.isEmpty()) {
            throw new EmptySearchException("No books correspond to the search");
        }
        user.getCollections().add(collection);
        collection.setUser(user);
        collection.setDescription("Automatically created Smart Collection");
        collection.setTitle(criteria.collectionName());
        collection.setBooks(new HashSet<>(booksResult));
        userRepository.save(user);
        var collections = user.getCollections();
        return collections.get(collections.size() - 1);
    }

    /// <summary>
    /// Retrieve all the Borrowings of the user with given username
    /// </summary>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    @Transactional
    public List<Loan> getBorrowings(String username) {
        Objects.requireNonNull(username);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("No user with username : " + username));
        return loanRepository.findAllByBorrowerIdFetchBookAndOwner(user.getId());
    }

    /// <summary>
    /// Retrieve all the Borrowing Requests of the user with given username
    /// </summary>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    @Transactional
    public List<Loan> getBorrowingRequests(String username) {
        Objects.requireNonNull(username);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("No user with username : " + username));
        return loanRepository.findAllByOwnerIdFetchBookAndBorrower(user.getId());
    }

    public Optional<User> findById(long id) {
        return userRepository.findById(id);
    }


    public Optional<User> findByUsernameFetchCollections(String username) {
        Objects.requireNonNull(username);
        return userRepository.findByUsernameFetchCollections(username);
    }
    /// <summary>
    /// Retrieve the Borrowing with given id
    /// </summary>
    /// <exception cref="IllegalArgumentException">Thrown if no borrowing is found with the provided id.</exception>
    public Loan getUserBorrowing(Long id) {
        return loanRepository.getBorrowingDetails(id).orElseThrow(() -> new IllegalArgumentException("Borrowing not found"));
    }

    /**
     * Saves a user.
     *
     * @param user The user to save.
     */
    @Transactional
    public void save(User user) {
        userRepository.save(user);
    }

    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }



    public Optional<User> findByUsernameWithLoan(long id) {
        return userRepository.findUserWithLoan(id);
    }

    public Optional<User> findOwnerOfBook(Long bookId) {
        return userRepository.findOwnerOfBook(bookId);
    }
    
}
