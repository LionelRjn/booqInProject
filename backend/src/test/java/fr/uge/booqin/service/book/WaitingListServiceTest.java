package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.Address;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.WaitingListRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({WaitingListService.class, WaitingListServiceWithFailure.class})
public class WaitingListServiceTest {

    @Autowired
    private WaitingListService waitingListService;

    @Autowired
    private WaitingListRepository waitingListRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Book book;
    private User user;

    @BeforeEach
    void setup() {
        book = bookRepository.save(new Book("a", entityManager.persist(new Author("a")), "a", null, null, "a", 1, 1, null));
        var address = new Address(1, "1", 1, "1", Address.Country.FRANCE);
        user = userRepository.save(new User("a", "a", "a", "a@a.com", "aaaaaa", new Authority(Authority.AuthorityLevel.USER), address));

        System.out.println("Saved book ID: " + book.getId());
    }

    @Test
    public void testRegisterAndUnregisterWaitingList() {
        assertFalse(waitingListService.isUserRegistered(book.getId(), user.getUsername()));

        waitingListService.registerWaitingList(book.getId(), user.getUsername());
        assertTrue(waitingListService.isUserRegistered(book.getId(), user.getUsername()));

        waitingListService.unregisterWaitingList(book.getId(), user.getUsername());
        assertFalse(waitingListService.isUserRegistered(book.getId(), user.getUsername()));
    }

    @Test
    public void testToggleWaitingList() {
        assertTrue(waitingListService.toggleWaitingList(book.getId(), user.getUsername()));
        assertTrue(waitingListService.isUserRegistered(book.getId(), user.getUsername()));

        assertFalse(waitingListService.toggleWaitingList(book.getId(), user.getUsername()));
        assertFalse(waitingListService.isUserRegistered(book.getId(), user.getUsername()));
    }

    @Test
    public void testRegisterBooksToWaitingList() {
        var user2 = userRepository.save(MockUserUtils.withUsername("second"));
        waitingListService.registerWaitingList(book.getId(), user.getUsername());
        waitingListService.registerWaitingList(book.getId(), user2.getUsername());

        var result = waitingListService.registerBooksToWaitingList(book.getId(), 1);
        assertEquals(1, result.size());
        assertTrue(waitingListRepository.findByEntityAndUser(book.getId(), result.get(0).userName()).get().isHasBeenNotified());
    }

    @Test
    public void testResetHasBeenNotified() {
        waitingListService.registerWaitingList(book.getId(), user.getUsername());
        waitingListService.registerBooksToWaitingList(book.getId(), 1);
        var entry = waitingListRepository.findByEntityAndUser(book.getId(), user.getUsername()).get();
        assertTrue(entry.isHasBeenNotified());

        waitingListService.resetHasBeenNotifiedIfPresent(book.getId(), user.getUsername());
        assertFalse(entry.isHasBeenNotified());
    }

//    @Test
//    public void testConcurrentRegistration() throws InterruptedException {
//        var numThreads = 10;
//        var threads = new ArrayList<Thread>(numThreads);
//        IntStream.range(0, numThreads).forEach(i -> {
//            var thread = new Thread(() -> {
//                var address = new Address(1, "1", 1, "1", Address.Country.FRANCE);
//                var concurrentUser = userRepository.save(new User("a" + i, "a", "a", "a@a.com", "aaaaaa", new Authority(Authority.AuthorityLevel.USER), address));
//                waitingListService.registerWaitingList(book.getId(), concurrentUser.getUsername());
//            });
//            thread.start();
//            threads.add(thread);
//        });
//        for (var thread : threads) {
//            thread.join();
//        }
//        var entries = waitingListRepository.findAll();
//        assertEquals(numThreads, entries.size());
//    }
//
//    @Test
//    public void testConcurrentUnregistration() throws InterruptedException {
//        var numThreads = 10;
//        var threads = new ArrayList<Thread>(numThreads);
//        IntStream.range(0, numThreads).forEach(i -> {
//            var thread = new Thread(() -> {
//                var address = new Address(1, "1", 1, "1", Address.Country.FRANCE);
//                var concurrentUser = userRepository.save(new User("a" + i, "a", "a", "a@a.com", "aaaaaa", new Authority(Authority.AuthorityLevel.USER), address));
//                waitingListService.registerWaitingList(book.getId(), concurrentUser.getUsername());
//            });
//            thread.start();
//            threads.add(thread);
//        });
//        for (var thread : threads) {
//            thread.join();
//        }
//        var entries = waitingListRepository.findAll();
//        assertEquals(numThreads, entries.size());
//
//        threads.clear();
//
//        IntStream.range(0, numThreads).forEach(i -> {
//            var thread = new Thread(() -> {
//                var concurrentUser = userRepository.findByUsername("a" + i).orElseThrow();
//                waitingListService.unregisterWaitingList(book.getId(), concurrentUser.getUsername());
//            });
//            thread.start();
//            threads.add(thread);
//        });
//        for (var thread : threads) {
//            thread.join();
//        }
//        entries = waitingListRepository.findAll();
//        assertEquals(0, entries.size());
//    }
}