package fr.uge.booqin.model.book;

import fr.uge.booqin.controller.book.BookInfos;

import java.util.List;

public record BooksInfosByAuthor(String author, List<BookInfos> books) {
}
