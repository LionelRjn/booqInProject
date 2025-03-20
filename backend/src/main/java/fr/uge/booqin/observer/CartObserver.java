package fr.uge.booqin.observer;

import java.util.Set;

public interface CartObserver {
    void onBooksRented(String username, Set<Long> bookIds);
}