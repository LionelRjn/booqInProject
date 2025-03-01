package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserValidationService userValidationService;
    private final BookRepository bookRepository;

    /**
     * Registers a new user.
     *
     * @param user The user to register.
     * @throws NullPointerException if the user is null.
     */
    @Transactional
    public void registerUser(User user) {
        Objects.requireNonNull(user);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        user = userRepository.save(user);
        userValidationService.registerValidation(user);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        //System.out.println("Authenticated user: " + authentication.getPrincipal());
        //System.out.println("a \n a \n a \n a");
    }

    /**
     * Checks the authentication status of the current user.
     * Prints the username if authenticated, otherwise indicates no user is authenticated.
     */
    public void checkAuthenticationStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            System.out.println("Connected user: " + authentication.getName());
        } else {
            System.out.println("No authenticated user.");
        }
    }

    /**
     * Authenticates a user by verifying the username and password.
     *
     * @param username The username.
     * @param password The password.
     * @return {@code true} if authentication is successful, otherwise {@code false}.
     * @throws NullPointerException if either username or password is null.
     */
    public boolean authenticate(String username, String password) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(password);
        return findByUsername(username)
                .map(user -> passwordEncoder.matches(password, user.getPassword()))
                .orElse(false);
    }

    /**
     * Finds a user by username.
     *
     * @param username The username to search for.
     * @return An {@code Optional<User>} containing the user if found, otherwise empty.
     * @throws NullPointerException if the username is null.
     */
    public Optional<User> findByUsername(String username) {
        Objects.requireNonNull(username);
        return userRepository.findByUsernameIgnoreCase(username);
    }

    /**
     * Finds a user by email.
     *
     * @param email The email to search for.
     * @return An {@code Optional<User>} containing the user if found, otherwise empty.
     * @throws NullPointerException if the email is null.
     */
    public Optional<User> findByMail(String email) {
        Objects.requireNonNull(email);
        return userRepository.findByEmail(email);
    }

    /**
     * Validates a user based on a validation code.
     *
     * @param validationCode The validation code.
     * @return {@code true} if validation is successful, otherwise {@code false}.
     * @throws NullPointerException if the validation code is null.
     */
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

    /**
     * Searches for users based on the search criteria.
     *
     * @param search The search object containing the criteria and content.
     * @return A list of users matching the search criteria.
     */
    public List<User> search(Search search) {
        return switch (search.criteria()) {
            case ALL, USERS -> userRepository.findByUsernameContainingIgnoreCase(search.content());
            case CATEGORIES, COLLECTIONS, BOOKS, AUTHORS -> List.of();
        };
    }

    @Transactional
    public void addCollectionToUser(String username, BookCollection collection){
        Objects.requireNonNull(username);
        Objects.requireNonNull(collection);
        var user = userRepository.findByIdFetchCollections(username)
                .orElseThrow(() -> new IllegalArgumentException("No user with username : " + username));

        user.getCollections().add(collection);
        collection.setUser(user);
        userRepository.save(user);
    }

    @Transactional
    public BookCollection createSmartCollection(String username, SmartCollectionCriteria criteria) throws EmptySearchException {
        Objects.requireNonNull(username);
        Objects.requireNonNull(criteria);
        var user = userRepository.findByIdFetchCollections(username)
                .orElseThrow(() -> new IllegalArgumentException("No user with username : " + username));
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
}
