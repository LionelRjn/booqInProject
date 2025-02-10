package fr.uge.booqin.controller.book;

import java.util.List;

public interface BookAPIAdapter {

    List<BookInfos> searchBooks(RegisterBookController.BookCriteria criteria);
}
