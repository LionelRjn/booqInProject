package fr.uge.booqin.utils;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.Set;

public class MockBookUtils {

    private static int i = 0;

    public static Book buildMockBook(String title, String author, String description, Set<Category> categories) {
        var book = new Book(title, new Author(author), description, null, "9781617292545", "mockPublisher", 1915, 78, null);
        book.addCategories(categories);
        return book;
    }

    public static Book fromName(String title) {
        return buildMockBook(title, "John Smith" + i++, "loremp ipsofihldbhgytcf lk,pnbuvyctctfvgh", Set.of());
    }

    public static Book fromAuthor(String authorName) {
        return buildMockBook("lorem Ipsum", authorName, "loremp ipsofihldbhgytcf lk,pnbuvyctctfvgh", Set.of());
    }

    public static Book withCategories(Set<Category> categories) {
        return buildMockBook("lorem Ipsum", "John Smith" + i++, "lorem ipsum vubdosnifjosbghjn", categories);
    }

    public static LoanableBook buildLoanableBook(Book book, User user) {
        return new LoanableBook(book, user);
    }
}
