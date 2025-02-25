package fr.uge.booqin.api;

import java.util.Map;
import java.util.Objects;

import static fr.uge.booqin.api.BookAPIAdapter.Criteria.*;

public interface QueryParametersStrategy {
    QueryParametersStrategy OPEN_LIBRARY_QUERY_PARAMETERS = new QueryParametersStrategy() {
        private final Map<BookAPIAdapter.Criteria, String> criteriaName = Map.of(
                TITLE, "title:",
                AUTHOR, "author:",
                PUBLISHER, "publisher:",
                ISBN, "isbn:"
        );

        @Override
        public String getParameterName(BookAPIAdapter.Criteria criteria) {
            Objects.requireNonNull(criteria);
            return criteriaName.get(criteria);
        }

        @Override
        public String getQueryParameterSeparator() {
            return "+";
        }
    };

    QueryParametersStrategy GOOGLE_BOOKS_QUERY_PARAMETERS = new QueryParametersStrategy() {
        private final Map<BookAPIAdapter.Criteria, String> criteriaName = Map.of(
                TITLE, "intitle:",
                AUTHOR, "inauthor:",
                PUBLISHER, "inpublisher:",
                ISBN, "isbn:"
        );

        @Override
        public String getParameterName(BookAPIAdapter.Criteria criteria) {
            Objects.requireNonNull(criteria);
            return criteriaName.get(criteria);
        }

        @Override
        public String getQueryParameterSeparator() {
            return "+";
        }
    };

    String getParameterName(BookAPIAdapter.Criteria criteria);

    String getQueryParameterSeparator();
}
