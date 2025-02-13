package fr.uge.booqin.controller.book;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Objects;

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
            separator = "";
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

    private record ImageLink(String smallThumbnail, String thumbnail) {

    }

    private record IndustryIdentifier(String type, String identifier) {

    }

    private record VolumeInfo(
            String title,
            List<String> authors,
            String publisher,
            String publishedDate,
            String description,
            List<IndustryIdentifier> industryIdentifiers,
            int pageCount,
            List<String> categories,
            ImageLink imageLinks,
            String language) {

    }

    private record Item(VolumeInfo volumeInfo) {

    }

    private record QueryInfo(int totalItems, List<Item> items) {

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
                .bodyToMono(new ParameterizedTypeReference<QueryInfo>() {})
                .block();
        System.out.println(infos);
        return null;
    }
}
