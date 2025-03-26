package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchCriteria;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.CategoryRepository;
import fr.uge.booqin.utils.MockBookUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.security.Principal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class BookServiceMockTest {

    @MockitoBean
    private BookRepository bookRepository;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @Autowired
    private BookService bookService;

    @MockitoBean
    private Principal principal;

    @MockitoBean
    private Authentication authentication;

    @MockitoBean
    private SecurityContext securityContext;


    @Test
    public void whenSearchAllThenShouldReturnBooks() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(bookRepository.findByGlobalSearch(Mockito.any(String.class))).thenReturn(books);
        var search = new Search("Content", SearchCriteria.ALL);
        var result = bookService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(books, result);
    }

    @Test
    public void whenSearchBooksThenShouldReturnBooks() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(bookRepository.findByGlobalSearch(Mockito.any(String.class))).thenReturn(books);
        var search = new Search("Content", SearchCriteria.BOOKS);
        var result = bookService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(books, result);
    }

    @Test
    public void whenSearchUsersThenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.USERS);
        var result = bookService.search(search);
        Mockito.verifyNoInteractions(bookRepository);
        Mockito.verifyNoInteractions(categoryRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchCollectionsThenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.COLLECTIONS);
        var result = bookService.search(search);
        Mockito.verifyNoInteractions(bookRepository);
        Mockito.verifyNoInteractions(categoryRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchCategoriesThenShouldReturnEmptyListIfCategoryIsNotFound() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(categoryRepository.findByNameIgnoreCase("bad")).thenReturn(Optional.empty());

        var search = new Search("bad", SearchCriteria.CATEGORIES);
        var result = bookService.search(search);
        Mockito.verifyNoInteractions(bookRepository); // Verify that bookRepository is not invoked when category is not found
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchCategoriesThenShouldReturnBooksIfCategoryIsFound() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(categoryRepository.findByNameIgnoreCase("good")).thenReturn(Optional.of(new Category("good")));
        Mockito.when(bookRepository.findByCategoriesIsContaining(Mockito.any(Category.class))).thenReturn(books);

        var search = new Search("good", SearchCriteria.CATEGORIES);
        var result = bookService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(books, result);
    }

    @Test
    public void whenSearchAuthorsThenShouldReturnBooks() {
        var books = List.of(MockBookUtils.fromName("Histoire de la france"), MockBookUtils.fromAuthor("Jack Histoire"),
                MockBookUtils.withCategories(Set.of(new Category("Histoire"), new Category("Romance"))));
        Mockito.when(bookRepository.findByAuthor_NameContainingIgnoreCase(Mockito.any(String.class))).thenReturn(books);
        var search = new Search("bad", SearchCriteria.AUTHORS);
        var result = bookService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(books, result);
    }

    @Test
    void shouldReturnFalseWhenPrincipalIsNull() {
        SecurityContextHolder.setContext(securityContext);
        Assertions.assertFalse(BookService.userCanDeleteBook(null));
    }

    @Test
    void shouldReturnFalseWhenUserHasNoAuthorities() {
        SecurityContextHolder.setContext(securityContext);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.getAuthorities()).thenReturn(List.of());

        Assertions.assertFalse(BookService.userCanDeleteBook(principal));
    }

    @Test
    void shouldReturnFalseWhenUserHasNoAdminRole() {
        SecurityContextHolder.setContext(securityContext);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) List.of(new SimpleGrantedAuthority("ROLE_USER")));

        Assertions.assertFalse(BookService.userCanDeleteBook(principal));
    }

    @Test
    void shouldReturnTrueWhenUserHasAdminRole() {
        SecurityContextHolder.setContext(securityContext);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        Assertions.assertTrue(BookService.userCanDeleteBook(principal));
    }

    @Test
    void shouldReturnTrueWhenUserHasMultipleRolesIncludingAdmin() {
        SecurityContextHolder.setContext(securityContext);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) List.of(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN")));

        Assertions.assertTrue(BookService.userCanDeleteBook(principal));
    }
}
