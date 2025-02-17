package fr.uge.booqin.utils;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

public class MockCollectionUtils {

    public static BookCollection withTitle(String title) {
        BookCollection bookCollection = new BookCollection();
        bookCollection.setTitle(title);
        return bookCollection;
    }
}
