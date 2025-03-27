package fr.uge.booqin.service.search;

import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchCriteria;
import fr.uge.booqin.model.search.SearchResult;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class DefaultSearchStrategyTest {

    @Mock
    private BookService bookService;

    @Mock
    private CollectionService collectionService;

    @Mock
    private UserService userService;

    @InjectMocks
    private DefaultSearchStrategy defaultSearchStrategy;


    @Test
    void testSearch_ReturnsCompleteResult() {
        Search search = new Search("java", SearchCriteria.ALL);

        when(bookService.search(any())).thenReturn(List.of(MockBookUtils.fromName("Java Programming")));
        when(collectionService.search(any())).thenReturn(List.of(MockCollectionUtils.publicCollectionWithTitle("Java")));
        when(userService.search(any())).thenReturn(List.of(MockUserUtils.withUsername("Sami")));

        SearchResult result = defaultSearchStrategy.search(search);

        assertNotNull(result);
        assertEquals(1, result.books().size());
        assertEquals(1, result.collections().size());
        assertEquals(1, result.users().size());

        verify(bookService, times(1)).search(search);
        verify(collectionService, times(1)).search(search);
        verify(userService, times(1)).search(search);
    }

    @Test
    void testSearch_EmptyResults() {
        Search search = new Search("java", SearchCriteria.ALL);

        when(bookService.search(search)).thenReturn(List.of());
        when(collectionService.search(search)).thenReturn(List.of());
        when(userService.search(search)).thenReturn(List.of());

        SearchResult result = defaultSearchStrategy.search(search);

        assertNotNull(result);
        assertTrue(result.books().isEmpty());
        assertTrue(result.collections().isEmpty());
        assertTrue(result.users().isEmpty());
    }

    @Test
    void testSearch_NullSearch() {
        assertThrows(NullPointerException.class, () -> defaultSearchStrategy.search(null));
    }
}