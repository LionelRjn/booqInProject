package fr.uge.booqin.service.collection;


import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.model.searchbar.SearchCriteria;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.CategoryRepository;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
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
class CollectionServiceTest {

    @Mock
    private CollectionRepository collectionRepository;

    @InjectMocks
    private CollectionService collectionService;


    @Test
    public void whenSearchAll_thenShouldReturnBooks() {
        var collections = List.of(MockCollectionUtils.withTitle("collection 1"),
                MockCollectionUtils.withTitle("collection 2"), MockCollectionUtils.withTitle("collection 3"));
        Mockito.when(collectionRepository.findByTitleContainingIgnoreCase(Mockito.any(String.class))).thenReturn(collections);
        var search = new Search("Content", SearchCriteria.ALL);
        var result = collectionService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(collections, result);
    }

    @Test
    public void whenSearchCollections_thenShouldReturnBooks() {
        var collections = List.of(MockCollectionUtils.withTitle("collection 1"),
                MockCollectionUtils.withTitle("collection 2"), MockCollectionUtils.withTitle("collection 3"));
        Mockito.when(collectionRepository.findByTitleContainingIgnoreCase(Mockito.any(String.class))).thenReturn(collections);
        var search = new Search("Content", SearchCriteria.COLLECTIONS);
        var result = collectionService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(collections, result);
    }

    @Test
    public void whenSearchBooks_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.BOOKS);
        var result = collectionService.search(search);
        Mockito.verifyNoInteractions(collectionRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchUsers_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.USERS);
        var result = collectionService.search(search);
        Mockito.verifyNoInteractions(collectionRepository);
        Assertions.assertTrue(result.isEmpty());
    }


    @Test
    public void whenSearchCategories_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.CATEGORIES);
        var result = collectionService.search(search);
        Mockito.verifyNoInteractions(collectionRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchAuthors_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.AUTHORS);
        var result = collectionService.search(search);
        Mockito.verifyNoInteractions(collectionRepository);
        Assertions.assertTrue(result.isEmpty());
    }
}
