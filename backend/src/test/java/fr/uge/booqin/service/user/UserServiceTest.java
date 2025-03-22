package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchCriteria;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserServiceTest {

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private UserValidationService userValidationService;

    @MockitoBean // Mock du contexte de sécurité
    private SecurityContext securityContext;

    @MockitoBean
    private Authentication authentication;

    @MockitoBean
    private BookRepository bookRepository;

    @MockitoBean
    private LoanRepository loanRepository;

    @MockitoBean
    private UserFollowService userFollowService;

    @Autowired
    private UserService userService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
        // Initialisation des mocks avant chaque test
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
    }

    // le nom semble pas le bon ?
    @Test
    public void whenSearchAll_thenShouldReturnBooks() {
        var users = List.of(MockUserUtils.withUsername("yann"), MockUserUtils.withUsername("lionel"),
                MockUserUtils.withUsername("sylvain"), MockUserUtils.withUsername("sami"), MockUserUtils.withUsername("donia"));
        when(userRepository.findByUsernameContainingIgnoreCase(Mockito.any(String.class))).thenReturn(users);
        var search = new Search("Content", SearchCriteria.ALL);
        var result = userService.search(search);
        Mockito.verifyNoInteractions(userValidationService);
        Assertions.assertFalse(result.isEmpty());
        assertEquals(users, result);
    }

    @Test
    public void whenSearchUsers_thenShouldReturnBooks() {
        var users = List.of(MockUserUtils.withUsername("yann"), MockUserUtils.withUsername("lionel"),
                MockUserUtils.withUsername("sylvain"), MockUserUtils.withUsername("sami"), MockUserUtils.withUsername("donia"));
        when(userRepository.findByUsernameContainingIgnoreCase(Mockito.any(String.class))).thenReturn(users);
        var search = new Search("Content", SearchCriteria.USERS);
        var result = userService.search(search);
        Mockito.verifyNoInteractions(userValidationService);
        Assertions.assertFalse(result.isEmpty());
        assertEquals(users, result);
    }

    @Test
    public void whenSearchCollections_thenShouldReturnEmptyList() {
        var search = new Search("Content", SearchCriteria.COLLECTIONS);
        var result = userService.search(search);
        //Mockito.verifyNoInteractions(userValidationService); // there is a thread cleaning up inactive account that are not validated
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
        when(userRepository.findByUsernameFetchCollections(username)).thenReturn(Optional.of(user));
        when(userFollowService.findAllUsersByEntity(anyLong())).thenReturn(List.of(user)); // bypass the collectionObserver thing
        var collection = MockCollectionUtils.privateCollectionWithTitle("collection");
        userService.addCollectionToUser(username, collection);

        Assertions.assertTrue(user.getCollections().contains(collection));
        assertEquals(user, collection.getUser());
        Mockito.verify(userRepository).save(user);
    }

    @Test
    public void whenCreateSmartCollection_thenCollectionShouldBeAdded() {
        SmartCollectionCriteria criteria = new SmartCollectionCriteria(
                "Java", "Java", "John Doe", 2020, 2010, "Tech Publisher", "Programming"
        );
        var username = "toto";
        var user = MockUserUtils.withUsername(username);
        var book = MockBookUtils.fromName("Java Programming");
        when(userRepository.findByUsernameFetchCollections(username)).thenReturn(Optional.of(user));
        when(bookRepository.findByAdvancedSearch(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(List.of(book));
        assertDoesNotThrow(() -> {
            var col = userService.createSmartCollection(username, criteria);
            Mockito.verify(userRepository).save(user);
            Assertions.assertTrue(user.getCollections().contains(col));
        });
    }

    @Test
    public void whenCreateSmartCollection_thenCollectionShouldNotBeAddedIfSearchIsEmpty() {
        SmartCollectionCriteria criteria = new SmartCollectionCriteria(
                "Java", "Java", "John Doe", 2020, 2010, "Tech Publisher", "Programming"
        );
        var username = "toto";
        var user = MockUserUtils.withUsername(username);
        when(userRepository.findByUsernameFetchCollections(username)).thenReturn(Optional.of(user));
        when(bookRepository.findByAdvancedSearch(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(List.of());
        assertThrows(EmptySearchException.class, () -> userService.createSmartCollection(username, criteria));
        Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void whenCreateSmartCollection_WithNullUsername_ThenThrowException() {
        SmartCollectionCriteria criteria = new SmartCollectionCriteria(
                "Java", "Java", "John Doe", 2020, 2010, "Tech Publisher", "Programming"
        );

        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            userService.createSmartCollection(null, criteria);
        });
        Mockito.verifyNoInteractions(bookRepository);
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    public void whenCreateSmartCollection_WithNullCriteria_ThenThrowException() {
        String username = "testUser";

        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            userService.createSmartCollection(username, null);
        });
        Mockito.verifyNoInteractions(bookRepository);
        Mockito.verifyNoInteractions(userRepository);
    }


    @Test
    void whenAuthenticate_withValidCredentials_thenShouldReturnTrue() {
        var user = new User();
        user.setUsername("Yann");
        user.setPassword(passwordEncoder.encode("azerty"));
        when(userRepository.findByUsername("Yann"))
                .thenReturn(Optional.of(user));

        boolean result = userService.authenticate("Yann", "azerty");

        // Vérifier que le repository a bien été appelé avec "Yann"
        Mockito.verify(userRepository).findByUsername("Yann");

        Assertions.assertTrue(result);
    }


    @Test
    void whenAuthenticate_withInvalidCredentials_thenShouldReturnFalse() {
        var user = new User();
        user.setUsername("Yann");
        user.setPassword(passwordEncoder.encode("azerty"));
        when(userRepository.findByUsernameIgnoreCase("Yannn"))
                .thenReturn(Optional.empty());

        when(userRepository.findByUsernameIgnoreCase("Yann"))
                .thenReturn(Optional.of(user));

        boolean resultWrongUsername = userService.authenticate("Yannn", "azerty");
        boolean resultWrongPassword = userService.authenticate("Yann", "azertyu");

        // Vérifier que le repository a bien été appelé avec "Yann"
        //Mockito.verify(userRepository).findByUsernameContainingIgnoreCase("Yann");

        Assertions.assertFalse(resultWrongUsername);
        Assertions.assertFalse(resultWrongPassword);

    }

    @Test
    void whenRegisterUser_thenUserIsSavedWithEncodedPassword() {
        var user = new User();
        user.setUsername("testUser");
        user.setPassword("password123");

        when(userRepository.save(Mockito.any(User.class))).thenReturn(user);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.doNothing().when(userValidationService).registerValidation(Mockito.any(User.class));

        userService.registerUser(user);

        Assertions.assertNotEquals("password123", user.getPassword()); // Vérifie que le mot de passe est encodé
        assertEquals(Authority.AuthorityLevel.USER, user.getAuthority().getAuthorityLevel());

        Mockito.verify(userRepository).save(user);
        Mockito.verify(userValidationService).registerValidation(user);
    }

    @Test
    void whenCheckAuthenticationStatus_withAuthenticatedUser_thenPrintsUser() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("authenticatedUser");

        userService.checkAuthenticationStatus();
        Mockito.verify(authentication, Mockito.times(1)).getName();
    }

    @Test
    void whenCheckAuthenticationStatus_withNoAuthenticatedUser_thenPrintsNoUser() {
        when(securityContext.getAuthentication()).thenReturn(null);

        userService.checkAuthenticationStatus();
        Mockito.verify(securityContext, Mockito.times(1)).getAuthentication();
    }

    @Test
    void whenFindByUsername_withExistingUser_thenShouldReturnUser() {
        var user = MockUserUtils.withUsername("existingUser");
        when(userRepository.findByUsername("existingUser"))
                .thenReturn(Optional.of(user));

        Optional<User> result = userService.findByUsername("existingUser");

        Assertions.assertTrue(result.isPresent());
        assertEquals("existingUser", result.get().getUsername());
    }

    @Test
    void whenFindByUsername_withNonExistingUser_thenShouldReturnEmpty() {
        when(userRepository.findByUsernameIgnoreCase("unknownUser"))
                .thenReturn(Optional.empty());

        Optional<User> result = userService.findByUsername("unknownUser");

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void whenFindByMail_withExistingEmail_thenShouldReturnUser() {
        var user = new User();
        user.setEmail("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByMail("test@example.com");

        Assertions.assertTrue(result.isPresent());
        assertEquals("test@example.com", result.get().getEmail());
    }

    @Test
    void whenFindByMail_withNonExistingEmail_thenShouldReturnEmpty() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        Optional<User> result = userService.findByMail("unknown@example.com");

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void whenUserValidations_withValidCode_thenShouldActivateUser() {
        var user = new User();
        user.setUsername("validUser");
        user.setActive(false);

        var validation = new UserValidation();
        validation.setCode("validCode");
        validation.setUser(user);
        validation.setExpired(Instant.now().plusSeconds(3600));

        when(userValidationService.findByCode("validCode")).thenReturn(Optional.of(validation));
        when(userRepository.findByUsername("validUser")).thenReturn(Optional.of(user));

        boolean result = userService.userValidations("validCode");

        Assertions.assertTrue(result);
        Assertions.assertTrue(user.isActive());
        Mockito.verify(userRepository).save(user);
    }

    @Test
    void whenUserValidations_withInvalidCode_thenShouldReturnFalse() {
        when(userValidationService.findByCode("invalidCode")).thenReturn(Optional.empty());

        boolean result = userService.userValidations("invalidCode");

        Assertions.assertFalse(result);
    }

    @Test
    void whenUserValidations_withExpiredCode_thenShouldReturnFalse() {
        var validation = new UserValidation();
        validation.setCode("expiredCode");
        validation.setExpired(Instant.now().minusSeconds(3600));

        when(userValidationService.findByCode("expiredCode")).thenReturn(Optional.of(validation));

        boolean result = userService.userValidations("expiredCode");

        Assertions.assertFalse(result);
    }


    @Test
    public void whenGetBorrowingRequests_WithNullUsername_ThenThrowException() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            userService.getBorrowingRequests(null);
        });
        Mockito.verifyNoInteractions(loanRepository);
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    public void whenGetBorrowingRequests_WithInvalidUsername_ThenThrowException() {
        when(userRepository.findByUsername(Mockito.anyString())).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> {
            userService.getBorrowingRequests("invalid username");
        });
        Mockito.verifyNoInteractions(loanRepository);
    }


    @Test
    public void whenGetBorrowingRequests_WithValidUsername_ThenReturnBorrowingRequests() {
        var user = MockUserUtils.withUsername("validUser");
        user.setId(1L);
        when(userRepository.findByUsername(Mockito.anyString())).thenReturn(Optional.of(user));
        var loan = new Loan();
        var loan2 = new Loan();
        when(loanRepository.findAllByOwnerIdFetchBookAndBorrower(Mockito.anyLong())).thenReturn(List.of(loan, loan2));
        assertDoesNotThrow(() -> {
            var result = userService.getBorrowingRequests("validUser");
            assertEquals(2, result.size());
            assertTrue(result.containsAll(List.of(loan, loan2)));
        });
    }

    @Test
    public void whenGetBorrowings_WithNullUsername_ThenThrowException() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            userService.getBorrowings(null);
        });
        Mockito.verifyNoInteractions(loanRepository);
        Mockito.verifyNoInteractions(userRepository);
    }

    @Test
    public void whenGetBorrowings_WithInvalidUsername_ThenThrowException() {
        when(userRepository.findByUsername(Mockito.anyString())).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> {
            userService.getBorrowings("invalid username");
        });
        Mockito.verifyNoInteractions(loanRepository);
    }


    @Test
    public void whenGetBorrowings_WithValidUsername_ThenReturnBorrowingRequests() {
        var user = MockUserUtils.withUsername("validUser");
        user.setId(1L);
        when(userRepository.findByUsername(Mockito.anyString())).thenReturn(Optional.of(user));
        var loan = new Loan();
        var loan2 = new Loan();
        when(loanRepository.findAllByBorrowerIdFetchBookAndOwner(Mockito.anyLong())).thenReturn(List.of(loan, loan2));
        assertDoesNotThrow(() -> {
            var result = userService.getBorrowings("validUser");
            assertEquals(2, result.size());
            assertTrue(result.containsAll(List.of(loan, loan2)));
        });
    }

    @Test
    void testGetUserBorrowing_Success() {
        Long borrowingId = 1L;
        Loan loan = new Loan();
        loan.setId(borrowingId);

        when(loanRepository.getBorrowingDetails(anyLong())).thenReturn(Optional.of(loan));

        Loan result = userService.getUserBorrowing(borrowingId);

        assertNotNull(result);
        assertEquals(borrowingId, result.getId());
        Mockito.verify(loanRepository, Mockito.times(1)).getBorrowingDetails(anyLong());
    }

    @Test
    void testGetUserBorrowing_NotFound() {
        when(loanRepository.getBorrowingDetails(anyLong())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.getUserBorrowing(1L)
        );
        assertEquals("Borrowing not found", exception.getMessage());
        Mockito.verify(loanRepository, Mockito.times(1)).getBorrowingDetails(anyLong());
    }
}