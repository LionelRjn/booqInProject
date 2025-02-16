package fr.uge.booqin.service.book;


import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.model.searchbar.SearchCriteria;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.CategoryRepository;
import fr.uge.booqin.utils.MockBookUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private BookService bookService;


    @Test
    public void whenSearchAll_thenShouldReturnBooks() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(bookRepository.findByGlobalSearch(Mockito.any(String.class))).thenReturn(books);
        var search = new Search("Content", SearchCriteria.ALL);
        var result = bookService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(books, result);
    }

    @Test
    public void whenSearchBooks_thenShouldReturnBooks() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(bookRepository.findByGlobalSearch(Mockito.any(String.class))).thenReturn(books);
        var search = new Search("Content", SearchCriteria.BOOKS);
        var result = bookService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(books, result);
    }

    @Test
    public void whenSearchUsers_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.USERS);
        var result = bookService.search(search);
        Mockito.verifyNoInteractions(bookRepository);
        Mockito.verifyNoInteractions(categoryRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchCollections_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.COLLECTIONS);
        var result = bookService.search(search);
        Mockito.verifyNoInteractions(bookRepository);
        Mockito.verifyNoInteractions(categoryRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchCategories_thenShouldReturnEmptyListIfCategoryIsNotFound() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(categoryRepository.findByName("bad")).thenReturn(Optional.empty());

        var search = new Search("bad", SearchCriteria.CATEGORIES);
        var result = bookService.search(search);
        Mockito.verifyNoInteractions(bookRepository); // Verify that bookRepository is not invoked when category is not found
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchCategories_thenShouldReturnBooksIfCategoryIsFound() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(categoryRepository.findByName("good")).thenReturn(Optional.of(new Category("good")));
        Mockito.when(bookRepository.findByCategoriesIsContaining(Mockito.any(Category.class))).thenReturn(books);

        var search = new Search("good", SearchCriteria.CATEGORIES);
        var result = bookService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(books, result);
    }

    @Test
    public void whenSearchAuthors_thenShouldReturnBooks() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(bookRepository.findByAuthor_NameContainingIgnoreCase(Mockito.any(String.class))).thenReturn(books);
        var search = new Search("bad", SearchCriteria.AUTHORS);
        var result = bookService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(books, result);
    }
}
