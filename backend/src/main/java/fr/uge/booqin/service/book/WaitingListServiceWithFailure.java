package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.WaitingListEntry;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.WaitingListRepository;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@AllArgsConstructor
public class WaitingListServiceWithFailure {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;
    private final WaitingListRepository waitingListRepository;

    @Transactional
    public void registerWaitingList(long bookId, String userName) {
        var user = userRepository.findByUsername(userName).orElseThrow();
        var book = bookRepository.findById(bookId).orElseThrow();
        var waitingListEntry = new WaitingListEntry(user, book);
        em.persist(waitingListEntry);
        book.getWaitingListEntries().add(waitingListEntry);
    }

    @Transactional
    public void unregisterWaitingList(long bookId, String userName) {
        var waitingListEntry = waitingListRepository.findByEntityAndUser(bookId, userName).orElseThrow();
        waitingListEntry.getEntity().removeWaitingListEntry(waitingListEntry);
        em.remove(waitingListEntry);
    }
}
