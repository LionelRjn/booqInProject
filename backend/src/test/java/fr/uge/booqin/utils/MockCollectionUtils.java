package fr.uge.booqin.utils;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;

public class MockCollectionUtils {

    public static BookCollection publicCollectionWithTitle(String title) {
        BookCollection bookCollection = new BookCollection();
        bookCollection.setTitle(title);
        bookCollection.setVisible(true);
        return bookCollection;
    }

    public static BookCollection privateCollectionWithTitle(String title) {
        BookCollection bookCollection = new BookCollection();
        bookCollection.setTitle(title);
        bookCollection.setVisible(false);
        return bookCollection;
    }

    public static BookCollection withTitleAndUser(String title, User user) {
        BookCollection bookCollection = new BookCollection();
        bookCollection.setTitle(title);
        bookCollection.setUser(user);
        return bookCollection;
    }
}
