package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.BookFollowRepository;
import fr.uge.booqin.repository.follow.CollectionFollowRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CollectionFollowServiceTest {

    @Mock
    private CollectionFollowRepository collectionFollowRepository;

    @InjectMocks
    private CollectionFollowService collectionFollowService;

    private User user;
    private BookCollection collection;
    private CollectionFollow collectionFollow;

    @BeforeEach
    void setUp() {
        user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        collection = MockCollectionUtils.publicCollectionWithTitle("Test Collection");
        collection.setId(1L);

        collectionFollow = new CollectionFollow(user, collection);
    }

    @Test
    void subscribe_shouldSaveCollectionFollowAndUpdateUser() {
        when(collectionFollowRepository.findAllFollowingCollections(user.getUsername()))
                .thenReturn(new ArrayList<>());

        collectionFollowService.subscribe(user, collection);

        verify(collectionFollowRepository).save(any(CollectionFollow.class));
        verify(collectionFollowRepository).findAllFollowingCollections(user.getUsername());
        assertFalse(user.getFollowingCollections().isEmpty());
    }

    @Test
    void unsubscribe_shouldDeleteCollectionFollowWhenExists() {
        when(collectionFollowRepository.findByUserAndEntity(user.getUsername(), collection))
                .thenReturn(collectionFollow);
        when(collectionFollowRepository.findAllFollowingCollections(user.getUsername()))
                .thenReturn(new ArrayList<>(List.of(collectionFollow)));

        collectionFollowService.unsubscribe(user, collection);

        verify(collectionFollowRepository).deleteById(new CompositeKeyUser(user.getId(), collection.getId()));
        verify(collectionFollowRepository).findAllFollowingCollections(user.getUsername());
        assertTrue(user.getFollowingCollections().isEmpty());
    }

    @Test
    void unsubscribe_shouldDoNothingWhenFollowDoesNotExist() {
        when(collectionFollowRepository.findByUserAndEntity(user.getUsername(), collection))
                .thenReturn(null);

        collectionFollowService.unsubscribe(user, collection);

        verify(collectionFollowRepository, never()).deleteById(any());
    }

    @Test
    void isFollowing_shouldReturnTrueWhenFollowing() {
        when(collectionFollowRepository.existsByUserAndEntity(user, collection))
                .thenReturn(true);

        boolean result = collectionFollowService.isFollowing(user, collection);

        assertTrue(result);
    }

    @Test
    void isFollowing_shouldReturnFalseWhenNotFollowing() {
        when(collectionFollowRepository.existsByUserAndEntity(user, collection))
                .thenReturn(false);

        boolean result = collectionFollowService.isFollowing(user, collection);

        assertFalse(result);
    }

    @Test
    void findFollows_shouldReturnFollowedCollections() {
        Set<BookCollection> expectedCollections = Set.of(collection);
        when(collectionFollowRepository.findAllEntityByUser(user.getUsername()))
                .thenReturn(List.copyOf(expectedCollections));

        Set<BookCollection> result = collectionFollowService.findFollows(user);

        assertEquals(expectedCollections, result);
    }

    @Test
    void findFollows_shouldReturnEmptySetWhenNoFollows() {
        when(collectionFollowRepository.findAllEntityByUser(user.getUsername()))
                .thenReturn(List.of());

        Set<BookCollection> result = collectionFollowService.findFollows(user);

        assertTrue(result.isEmpty());
    }
}