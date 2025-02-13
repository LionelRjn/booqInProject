package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.repository.book.BookRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@Service
public class BookService {
    private final BookRepository bookRepository;

    public Iterable<Book> search(String search) {
        return bookRepository.findByGlobalSearch(search);
    }
}
