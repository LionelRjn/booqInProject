package fr.uge.booqin.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.controller.book.RegisterBookController;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Objects;

public class OpenLibraryAPI implements BookAPIAdapter {
    private static final String OPEN_LIBRARY_API_BASE_URL = "https://openlibrary.org/search.json";
    private final WebClient webClient;

    public OpenLibraryAPI(WebClient webClient) {
        this.webClient = Objects.requireNonNull(webClient);
    }

    private record Docs(
            @JsonProperty("author_name") List<String> authors,
            @JsonProperty("first_publish_year") int publishYear,
            @JsonProperty("language") List<String> languages,
            String title) {
    }

    private record QueryInfo(int numFound, int start, int offset, List<Docs> docs) {

    }

    private static String buildQuery(RegisterBookController.BookCriteria criteria) {
        var builder = new StringBuilder();
        var separator = "";

        var title = criteria.title();
        var author = criteria.author();
        var publisher = criteria.publisher();
        var isbn = criteria.isbn();

        if (title != null) {
            builder.append(title);
            separator = "+";
        }
        if (author != null) {
            builder.append(separator).append("author:").append(author);
            separator = "+";
        }
        if (publisher != null) {
            builder.append(separator).append("publisher:").append(publisher);
            separator = "+";
        }
        if (isbn != null) {
            builder.append(separator).append("isbn:").append(isbn);
        }
        return builder.toString();
    }

    @Override
    public List<BookInfos> searchBooks(RegisterBookController.BookCriteria criteria) {
        var requestURL = UriComponentsBuilder.fromUriString(OPEN_LIBRARY_API_BASE_URL)
                .queryParam("q", buildQuery(criteria))
                .toUriString();
        System.out.println(requestURL);
        var infos = webClient.get()
                .uri(requestURL)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<QueryInfo>() {})
                .block();
        System.out.println(infos);
        return null;
    }
}
