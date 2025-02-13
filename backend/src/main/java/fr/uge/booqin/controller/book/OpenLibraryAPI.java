package fr.uge.booqin.controller.book;

import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Objects;

public class OpenLibraryAPI implements BookAPIAdapter {
    private final WebClient webClient;
    private final QueryBuilder queryBuilder = new QueryBuilder();

    public OpenLibraryAPI(WebClient webClient) {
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
            builder.append("https://openlibrary.org/search.json?q=");
        }

        private QueryBuilder title(String name) {
            if (name != null) {
                appendParameter("title:", name);
            }
            return this;
        }

        private QueryBuilder author(String author) {
            if (author != null) {
                appendParameter("author:", author);
            }
            return this;
        }

        private QueryBuilder publisher(String publisher) {
            if (publisher != null) {
                appendParameter("inpublisher:", publisher);
            }
            return this;
        }

        private QueryBuilder publishedYear(Integer year) {
            if (year != null) {
                appendParameter("publish_year:", "[* TO" + year + "]");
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
            return builder.toString();
        }
    }

    @Override
    public List<BookInfos> searchBooks(RegisterBookController.BookCriteria criteria) {
        return List.of();
    }
}
