package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.CategoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@Service
public class BookService {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    /***
     * @param search Search
     * @return Corresponding collection of Book based on the search criteria and content
     */
    @Transactional
    public List<Book> search(Search search) {
        return switch (search.criteria()) {
            case ALL, BOOKS -> bookRepository.findByGlobalSearch(search.content());
            case USERS, COLLECTIONS -> List.of();
            case AUTHORS -> bookRepository.findByAuthor_NameContainingIgnoreCase(search.content());
            case CATEGORIES -> {
                var cat = categoryRepository.findByName(search.content());
                yield cat.isEmpty() ? List.of() : bookRepository.findByCategoriesIsContaining(cat.get());
            }
        };
    }
}
