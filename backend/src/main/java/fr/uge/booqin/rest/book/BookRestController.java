package fr.uge.booqin.rest.book;

import fr.uge.booqin.api.BookApiService;
import fr.uge.booqin.api.BookInfosSanitizer;
import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.cart.ReservationStrategy;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.book.BookResponseDTO;
import fr.uge.booqin.model.book.BooksInfosByAuthor;
import fr.uge.booqin.model.book.LoanRequestDTO;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.book.WaitingListService;
import fr.uge.booqin.service.cart.CartService;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.ImageUtils;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.hibernate.validator.constraints.ISBN;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/// REST controller that provides an API endpoint to perform actions on books.
///
/// ## Endpoints
///
/// - `GET /api/v1/books/{id}`: Retrieves the details of a book based on its ID.
/// - `POST /api/v1/books/register-book` (Multipart Form-Data): Registers a new book.
/// - `POST /admin/remove-book/{id}`: Removes a book with the specified ID.
/// - `POST /books/register-book/{isbn}`: Registers a book by its ISBN.
/// - `POST /books/register-books-by-author`: Registers a batch of books associated with a given author.
/// - `POST /books/lend/{id}`: Adds a book to the user's loanable collection.
@RestController
@RequestMapping("/api/v1")
@Validated
public class BookRestController {
    private final BookService bookService;
    private final BookFollowService bookFollowService;
    private final BookApiService bookApiService;
    private final UserService userService;
    private final LoanableBookService loanableBookService;
    private final WaitingListService waitingListService;
    private final CartService cartService;
    private final MessageSource messageSource;
    private final Validator validator;

    /// Initializes the REST controller with necessary dependencies.
    ///
    /// @param bookService The service handling book operations.
    /// @param messageSource The message source for localization.
    /// @param validator The validator to validate values in the book register form.
    /// @throws NullPointerException if any parameter is null.
    public BookRestController(
            BookService bookService,
            BookFollowService bookFollowService,
            BookApiService bookApiService,
            UserService userService,
            LoanableBookService loanableBookService,
            WaitingListService waitingListService,
            CartService cartService,
            MessageSource messageSource,
            Validator validator) {
        this.bookService = Objects.requireNonNull(bookService);
        this.bookFollowService = Objects.requireNonNull(bookFollowService);
        this.bookApiService = Objects.requireNonNull(bookApiService);
        this.userService = Objects.requireNonNull(userService);
        this.loanableBookService = Objects.requireNonNull(loanableBookService);
        this.waitingListService = Objects.requireNonNull(waitingListService);
        this.cartService = Objects.requireNonNull(cartService);
        this.messageSource = Objects.requireNonNull(messageSource);
        this.validator = Objects.requireNonNull(validator);
    }

    /// Retrieves a book by its identifier.
    ///
    /// @param id The identifier of the book to be retrieved.
    /// @return A {@link BookDetailsDTO} containing the book's details.
    /// @throws BookNotFoundException if the book with the given ID doesn't exist.
    @GetMapping("/books/{id}")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable long id, Principal principal) {
        boolean isFollowing = false;
        String followText = "S'abonner";
        if (principal != null) {
            var bookDetails =  bookService.getBookDetails(principal.getName(), id);
            var user = userService.findByUsername(principal.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            isFollowing = bookFollowService.isFollowing(user, bookDetails.id());
            followText = isFollowing ? "Se désabonner" : "S'abonner";
            return ResponseEntity.ok( new BookResponseDTO(bookDetails, isFollowing, followText));
        }
        var book = bookService.findByIdFetchCategoriesAndAuthor(id).orElseThrow(() -> new BookNotFoundException(id));
        return ResponseEntity.ok( new BookResponseDTO(BookDetailsDTO.from(book, 0, false), isFollowing, followText));
    }

    /// Validates and extracts the uploaded book cover image.
    ///
    /// @param file The uploaded image file.
    /// @param errors A map to store validation errors.
    /// @return A byte array of the resized image if valid, otherwise `null`.
    private byte[] validateAndExtractImage(MultipartFile file, HashMap<String, String> errors) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (!ImageUtils.isImage(file)) {
            var errorMessage = messageSource.getMessage(
                    "book.form.register.cover.error.format",
                    new Object[]{},
                    LocaleContextHolder.getLocale());
            errors.put("cover", errorMessage);
            return null;
        }
        try {
            return ImageUtils.resizeImage(file.getBytes());
        } catch (IOException e) {
            var errorMessage = messageSource.getMessage(
                    "book.form.register.cover.error.open",
                    new Object[]{},
                    LocaleContextHolder.getLocale());
            errors.put("cover", errorMessage);
            return null;
        }
    }

    /// Registers a new book.
    ///
    /// ## Returns
    /// - `200 OK` with the registered book's ID if successful.
    /// - `400 Bad Request` if validation errors occur.
    /// - `409 Conflict` if a similar book already exists.
    /// - `413 Payload Too Large` if the file is too big.
    ///
    /// @param bookInfos The book information to register.
    /// @param file The optional book cover image.
    /// @return A response entity with success or error information.
    @PostMapping(path = "/register-book-form", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registerBook(
            @RequestPart("bookInfos") BookInfos bookInfos,
            @RequestPart(value = "cover", required = false) MultipartFile file) {
        var imageError = new HashMap<String, String>();
        var cover = validateAndExtractImage(file, imageError);
        var violations = validator.validate(bookInfos);
        if (!violations.isEmpty() || !imageError.isEmpty()) {
            var errors = violations.stream()
                    .collect(Collectors.toMap(v -> v.getPropertyPath().toString(), ConstraintViolation::getMessage));
            errors.putAll(imageError);
            return ResponseEntity.badRequest().body(errors);
        }

        var similarBookOpt = bookService.findByInfos(bookInfos);
        if (similarBookOpt.isPresent()) {
             var similarBook = similarBookOpt.orElseThrow();
             var body = Map.of("id", similarBook.getId(), "title", similarBook.getTitle(),
                     "author", similarBook.getAuthor().getName(), "publisher", similarBook.getPublisher(),
                     "publishedYear", similarBook.getPublishedYear());
             return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }

        if (cover != null) {
            bookInfos = bookInfos.updateCover(cover);
        }
        var persistedBook = bookService.registerBook(bookInfos);
        return ResponseEntity.ok(Map.of("id", persistedBook.getId()));
    }

    /// Registers a book by its ISBN, using external APIs if not already in the system.
    /// (used by the Android client)
    ///
    /// @param isbn A valid ISBN (10 or 13 digits, optionally ending with X).
    /// @return `200 OK` with the persisted book's ID in the response body.
    @PostMapping("/register-book/{isbn}")
    public ResponseEntity<?> registerBookByIsbn(@ISBN @PathVariable String isbn) {
        var persistedBook = bookService.findByISBN(isbn).orElseGet(() -> {
            var bookInfos = bookApiService.searchBookByISBN(isbn).orElseThrow(() -> new BookNotFoundException(isbn));
            return bookService.registerBook(bookInfos);
        });
        return ResponseEntity.ok(Map.of("id", persistedBook.getId()));
    }

    /// Registers a batch of books associated with a given author.
    /// (used by the Android client)
    ///
    /// @param booksInfosByAuthor The author's name and the list of books to register.
    /// @return `200 OK` with the number of books successfully persisted.
    @PostMapping("/register-books-by-author")
    public ResponseEntity<?> registerBooksByAuthor(@RequestBody BooksInfosByAuthor booksInfosByAuthor) {
        var sanitized = booksInfosByAuthor.books().stream().map(BookInfosSanitizer::sanitize).toList();
        var persistedBooks = bookService.registerBooksByAuthor(booksInfosByAuthor.author(), sanitized);
        return ResponseEntity.ok(Map.of("persisted", persistedBooks.size()));
    }

    /// Deletes a book by its ID, accessible only to administrators.
    ///
    /// ## Returns
    /// - `204 No Content` if the book was successfully removed.
    /// - `404 Not Found` if the book does not exist.
    ///
    /// @param id The ID of the book to remove.
    /// @return A `ResponseEntity` indicating the result of the deletion.
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/remove-book/{id}")
    public ResponseEntity<?> removeBook(@PathVariable long id) {
        if (!bookService.removeBook(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("book.get.notFound");
        }
        return ResponseEntity.noContent().build();
    }

    /// Adds a book to the user's loanable collection.
    ///
    /// @param user The authenticated user making the request.
    /// @param id The ID of the book to lend.
    /// @param loanRequest The validated DTO containing loan request details.
    /// @return `201 Created` if the book was successfully added to the loanable collection, `400 Bad Request` if validation fails.
    @PostMapping("/books/lend/{id}")
    public ResponseEntity<?> addLoanableBook(
            @AuthenticationPrincipal User user,
            @PathVariable long id,
            @Valid @RequestBody LoanRequestDTO loanRequest) {
        var violations = validator.validate(loanRequest);
        if (!violations.isEmpty()) {
            return ResponseEntity.badRequest().body("loanRequest.range");
        }
        var loanableBooks = loanableBookService.registerLoanableBookForUser(user.getUsername(), id, loanRequest.quantity());
        var reservations = waitingListService.registerBooksToWaitingList(id, loanableBooks.size());
        reservations.forEach(reservation -> {
            cartService.addBookToUserCart(reservation.userName(), reservation.bookId(), ReservationStrategy.WAITING_LIST);
        });
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
