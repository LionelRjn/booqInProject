package fr.uge.booqin.utils;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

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


}
