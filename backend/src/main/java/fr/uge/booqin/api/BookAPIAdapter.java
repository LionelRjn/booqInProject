package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.controller.book.RegisterBookController;

import java.util.List;

public interface BookAPIAdapter {

    List<BookInfos> searchBooks(RegisterBookController.BookCriteria criteria);
}
