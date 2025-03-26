package fr.uge.booqin.service.collection;


import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchCriteria;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.utils.MockCollectionUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CollectionServiceTest {

    @MockitoBean
    private CollectionRepository collectionRepository;

    @MockitoBean
    private AuthorService authorService;

    @Autowired
    private CollectionService collectionService;
    @MockitoBean
    private UserRepository userRepository;

    @Test
    public void whenSearchAll_thenShouldReturnCollections() {
        var collections = List.of(MockCollectionUtils.publicCollectionWithTitle("collection 1"),
                MockCollectionUtils.publicCollectionWithTitle("collection 2"), MockCollectionUtils.publicCollectionWithTitle("collection 3"));
        Mockito.when(collectionRepository.findByTitleContainingIgnoreCaseAndVisibleTrue(Mockito.any(String.class))).thenReturn(collections);
        var search = new Search("Content", SearchCriteria.ALL);
        var result = collectionService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(collections, result);
    }

    @Test
    public void whenSearchCollections_thenShouldReturnCollections() {
        var collections = List.of(MockCollectionUtils.publicCollectionWithTitle("collection 1"),
                MockCollectionUtils.publicCollectionWithTitle("collection 2"), MockCollectionUtils.publicCollectionWithTitle("collection 3"));
        Mockito.when(collectionRepository.findByTitleContainingIgnoreCaseAndVisibleTrue(Mockito.any(String.class))).thenReturn(collections);
        var search = new Search("Content", SearchCriteria.COLLECTIONS);
        var result = collectionService.search(search);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(collections, result);
    }

    @Test
    public void whenSearchCollectionsEvenPrivate_thenShouldReturnCollections() {
        var collections = List.of(MockCollectionUtils.publicCollectionWithTitle("collection 1"),
                MockCollectionUtils.publicCollectionWithTitle("collection 2"), MockCollectionUtils.privateCollectionWithTitle("collection 3"));
        Mockito.when(collectionRepository.findByTitleContainingIgnoreCase(Mockito.any(String.class))).thenReturn(collections);
        var search = new Search("Content", SearchCriteria.COLLECTIONS);
        var result = collectionService.searchIncludingPrivate(search);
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

    @Test
    public void whenFindById_thenShouldReturnCollection() {
        var collection = MockCollectionUtils.publicCollectionWithTitle("collection");
        Mockito.when(collectionRepository.findById(1L)).thenReturn(Optional.of(collection));
        var result = collectionService.findById(1L);
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(collection, result.get());
    }

    @Test
    public void whenFindById_thenShouldReturnEmpty() {
        Mockito.when(collectionRepository.findById(1L)).thenReturn(Optional.empty());
        var result = collectionService.findById(1L);
        Assertions.assertFalse(result.isPresent());
    }

    @Test
    public void whenFindAllByUserUsername_thenShouldReturnCollections() {
        var collections = Set.of(
                MockCollectionUtils.publicCollectionWithTitle("collection 1"),
                MockCollectionUtils.publicCollectionWithTitle("collection 2")
        );
        Mockito.when(collectionRepository.findAllByUserUsername("user1")).thenReturn(collections);
        var result = collectionService.findAllByUserUsername("user1");
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(collections, result);
    }

    @Test
    public void whenUpdateAfterEdit_thenShouldUpdateCollection() {
        var existingCollection = MockCollectionUtils.publicCollectionWithTitle("Old Title");
        existingCollection.setId(1L);
        // <Observer>
        var user = new User();
        user.setId(1L);
        existingCollection.setUser(user);
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        // </Observer>
        var updatedCollection = MockCollectionUtils.publicCollectionWithTitle("New Title");
        updatedCollection.setId(1L);
        updatedCollection.setDescription("Updated Description");
        updatedCollection.setVisible(false);

        Mockito.when(collectionRepository.findById(1L)).thenReturn(Optional.of(existingCollection));
        collectionService.updateAfterEdit(updatedCollection);
        Mockito.verify(collectionRepository).save(Mockito.argThat(c ->
                c.getTitle().equals("New Title") &&
                        c.getDescription().equals("Updated Description") &&
                        !c.isVisible()
        ));
    }

    @Test
    public void whenDelete_thenShouldRemoveCollection() {
        var collection = MockCollectionUtils.publicCollectionWithTitle("collection");
        collection.setId(1L);
        Mockito.when(collectionRepository.findById(1L)).thenReturn(Optional.of(collection));
        collectionService.delete(1L);
        Mockito.verify(collectionRepository).deleteById(1L);
    }

    @Test
    public void whenDeleteNonExistentCollection_thenShouldThrowException() {
        Mockito.when(collectionRepository.findById(1L)).thenReturn(Optional.empty());
        var exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            collectionService.delete(1L);
        });
        Assertions.assertEquals("No collection with id : 1", exception.getMessage());
    }
}
