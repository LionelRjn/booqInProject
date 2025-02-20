package fr.uge.booqin.service.user;


import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchCriteria;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserValidationService userValidationService;

    @InjectMocks
    private UserService userService;


    @Test
    public void whenSearchAll_thenShouldReturnBooks() {
        var users = List.of(MockUserUtils.withUsername("yann"), MockUserUtils.withUsername("lionel"),
                MockUserUtils.withUsername("sylvain"), MockUserUtils.withUsername("sami"), MockUserUtils.withUsername("donia"));
        Mockito.when(userRepository.findByUsernameContainingIgnoreCase(Mockito.any(String.class))).thenReturn(users);
        var search = new Search("Content", SearchCriteria.ALL);
        var result = userService.search(search);
        Mockito.verifyNoInteractions(userValidationService);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(users, result);
    }

    @Test
    public void whenSearchUsers_thenShouldReturnBooks() {
        var users = List.of(MockUserUtils.withUsername("yann"), MockUserUtils.withUsername("lionel"),
                MockUserUtils.withUsername("sylvain"), MockUserUtils.withUsername("sami"), MockUserUtils.withUsername("donia"));
        Mockito.when(userRepository.findByUsernameContainingIgnoreCase(Mockito.any(String.class))).thenReturn(users);
        var search = new Search("Content", SearchCriteria.USERS);
        var result = userService.search(search);
        Mockito.verifyNoInteractions(userValidationService);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(users, result);
    }

    @Test
    public void whenSearchCollections_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.COLLECTIONS);
        var result = userService.search(search);
        Mockito.verifyNoInteractions(userValidationService);
        Mockito.verifyNoInteractions(userRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchBooks_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.BOOKS);
        var result = userService.search(search);
        Mockito.verifyNoInteractions(userValidationService);
        Mockito.verifyNoInteractions(userRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchCategories_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.CATEGORIES);
        var result = userService.search(search);
        Mockito.verifyNoInteractions(userValidationService);
        Mockito.verifyNoInteractions(userRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenSearchAuthors_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.AUTHORS);
        var result = userService.search(search);
        Mockito.verifyNoInteractions(userValidationService);
        Mockito.verifyNoInteractions(userRepository);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void whenAddCollectionToUser_thenCollectionShouldBeAdded() {
        var username = "toto";
        var user = MockUserUtils.withUsername(username);
        Mockito.when(userRepository.findByIdFetchCollections(username)).thenReturn(Optional.of(user));
        var collection = MockCollectionUtils.privateCollectionWithTitle("collection");
        userService.addCollectionToUser(username, collection);

        Assertions.assertTrue(user.getCollections().contains(collection));
        Assertions.assertEquals(user, collection.getUser());
        Mockito.verify(userRepository).save(user);
    }
}
