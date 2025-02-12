package fr.uge.booqin.controller.book;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class GoogleBooksAPI implements BookAPIAdapter {
    private final WebClient webClient;
    private final QueryBuilder queryBuilder = new QueryBuilder();

    public GoogleBooksAPI(WebClient webClient) {
        this.webClient = Objects.requireNonNull(webClient);
    }

    private static class QueryBuilder {
        private final StringBuilder builder = new StringBuilder();
        private String separator = "";

        private void appendParameter(String parameter, String value) {
            builder.append(separator).append(parameter);
            builder.append(String.join("+", value.split("\\s+")));
            separator = "&";
        }

        private void clearQuery() {
            builder.setLength(0);
            builder.append("https://www.googleapis.com/books/v1/volumes?q=");
        }

        private QueryBuilder title(String name) {
            if (name != null) {
                appendParameter("intitle:", name);
            }
            return this;
        }

        private QueryBuilder author(String author) {
            if (author != null) {
                appendParameter("inauthor:", author);
            }
            return this;
        }

        private QueryBuilder publisher(String publisher) {
            if (publisher != null) {
                appendParameter("inpublisher:", publisher);
            }
            return this;
        }

        private QueryBuilder isbn(String isbn) {
            if (isbn != null) {
                appendParameter("isbn:", isbn);
            }
            return this;
        }

        private String build() {
            appendParameter("langRestrict=", "en");
            appendParameter("printType=", "books");
            return builder.toString();
        }
    }

    private record ImageLink(@JsonProperty String smallThumbnail, @JsonProperty String thumbnail) {

    }

    private record IndustryIdentifier(@JsonProperty String type, @JsonProperty String identifier) {

    }

    private record VolumeInfo(
            @JsonProperty String title,
            @JsonProperty List<String> authors,
            @JsonProperty String publisher,
            @JsonProperty String publishedDate,
            @JsonProperty String description,
            @JsonProperty List<IndustryIdentifier> industryIdentifiers,
            @JsonProperty int pageCount,
            @JsonProperty List<String> categories,
            @JsonProperty List<ImageLink> imageLinks,
            @JsonProperty String language) {

    }

    private record Item(@JsonProperty VolumeInfo volumeInfo) {

    }

    private record Infos(@JsonProperty List<Item> items) {

    }

    @Override
    public List<BookInfos> searchBooks(RegisterBookController.BookCriteria criteria) {
        queryBuilder.clearQuery();
        var request = queryBuilder.title(criteria.name())
                .author(criteria.author())
                .publisher(criteria.publisher())
                .isbn(criteria.isbn())
                .build();
        var infos = webClient.get()
                .uri(request)
                .retrieve()
                //.bodyToMono(Student[].class)
                .bodyToMono(new ParameterizedTypeReference<List<Infos>>() {})
                .block();
        System.out.println(infos);
        return null;
    }
}
