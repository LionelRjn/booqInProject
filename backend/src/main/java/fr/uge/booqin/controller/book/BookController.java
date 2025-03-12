package fr.uge.booqin.controller.book;

import fr.uge.booqin.api.GoogleBooksAPI;
import fr.uge.booqin.api.OpenLibraryAPI;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.comment.BookCommentService;
import fr.uge.booqin.service.vote.BookVoteService;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Base64;
import java.util.Objects;

/// Spring controller to manage the book details.
///
/// ## Endpoints
///
/// - `GET /books/{id}` : Retrieves book details by book identifier.
///
/// ## Dependencies
///
/// - {@link BookService} : Service to retrieve book information.
@Controller
@AllArgsConstructor
public class BookController {
    private final BookService bookService;
    private final BookVoteService bookVoteService;
    private final BookCommentService bookCommentService;

    /// Retrieves a book by its identifier and puts its details into a model.
    ///
    /// @param id The identifier of the book to be retrieved.
    /// @param model The model containing the attributes for the view.
    /// @param principal The currently authenticated user.
    /// @return The view `book/book-details` filled with book information.
    /// @throws ResponseStatusException if the book doesn't exist.
    @GetMapping("/books/{id}")
    public String getBook(@PathVariable long id, Model model, Principal principal) {
        var optBook = bookService.findById(id);
        if (optBook.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "book.get.notFound");
        }
        var book = optBook.orElseThrow();
        if (book.getCover() != null) {
            var coverImage = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(book.getCover());
            model.addAttribute("coverImage", coverImage);
        }
        model.addAttribute("book", book);

        // get number of votes
        var upvoteCount = book.getUpVoteCount();
        var downvoteCount = book.getDownVoteCount();
        model.addAttribute("upvoteCount", upvoteCount);
        model.addAttribute("downvoteCount", downvoteCount);

        // get the logged-in user's vote (if authenticated)
        if (principal != null) {
            model.addAttribute("userVote", bookVoteService.getUserVote(principal.getName(), book).orElse(null));
        } else {
            model.addAttribute("userVote", null);
        }

        var comments = bookCommentService.getCommentsForBook(id);
        model.addAttribute("comments", comments);
        return "book/book-details";
    }

    @Bean
    WebClient getWebClient(WebClient.Builder defaultBuilder) {
        return defaultBuilder.exchangeStrategies(ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(16 * 1024 * 1024)).build()).build();
    }

    @Bean
    public GoogleBooksAPI getGoogleBooksAPI(WebClient webClient) {
        return new GoogleBooksAPI(webClient);
    }

    @Bean
    public OpenLibraryAPI getOpenLibraryAPI(WebClient webClient) {
        return new OpenLibraryAPI(webClient);
    }
}
