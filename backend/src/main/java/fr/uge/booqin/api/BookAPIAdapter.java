package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.controller.book.RegisterBookController;

import java.util.List;

public interface BookAPIAdapter {

    List<BookInfos> searchBooks(RegisterBookController.BookCriteria criteria);

    enum Criteria {
        TITLE, AUTHOR, PUBLISHER, ISBN
    }

    static String buildQueryParameters(RegisterBookController.BookCriteria criteria, QueryParametersStrategy strategy) {
        var builder = new StringBuilder();
        var separator = "";

        var title = criteria.title();
        var author = criteria.author();
        var publisher = criteria.publisher();
        var isbn = criteria.isbn();

        if (title != null) {
            builder.append(title);
            separator = strategy.getQueryParameterSeparator();
        }
        if (author != null) {
            builder.append(separator).append(strategy.getParameterName(Criteria.AUTHOR)).append(author);
            separator = strategy.getQueryParameterSeparator();
        }
        if (publisher != null) {
            builder.append(separator).append(strategy.getParameterName(Criteria.PUBLISHER)).append(publisher);
            separator = strategy.getQueryParameterSeparator();
        }
        if (isbn != null) {
            builder.append(separator).append(strategy.getParameterName(Criteria.ISBN)).append(isbn);
        }
        return builder.toString();
    }
}
