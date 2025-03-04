package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;

@Service
public class BookApiService {
    private final GoogleBooksAPI googleBooksAPI;
    private final OpenLibraryAPI openLibraryAPI;

    public BookApiService(GoogleBooksAPI googleBooksAPI, OpenLibraryAPI openLibraryAPI) {
        this.googleBooksAPI = googleBooksAPI;
        this.openLibraryAPI = openLibraryAPI;
    }

    public List<BookInfos> searchBooksByAuthor(String author, int page) {
        var criteria = new BookAPIAdapter.BookCriteria(null, author, null, null, page);
        var books = new ArrayList<BookInfos>();
        books.addAll(googleBooksAPI.searchBooks(criteria).bookInfos());
        books.addAll(openLibraryAPI.searchBooks(criteria).bookInfos());
        return books;
    }
}
