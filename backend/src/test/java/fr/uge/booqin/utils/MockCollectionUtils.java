package fr.uge.booqin.utils;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;

public class MockCollectionUtils {

    public static BookCollection withTitle(String title) {
        BookCollection bookCollection = new BookCollection();
        bookCollection.setTitle(title);
        return bookCollection;
    }

    public static BookCollection withTitleAndUser(String title, User user) {
        var bookCollection = withTitle(title);
        bookCollection.setUser(user);
        return bookCollection;
    }
}
