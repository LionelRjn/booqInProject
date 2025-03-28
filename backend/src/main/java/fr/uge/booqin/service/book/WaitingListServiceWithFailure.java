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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class WaitingListServiceWithFailure {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final WaitingListRepository waitingListRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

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

    @Transactional
    public List<WaitingListService.WaitingListReservation> registerBooksToWaitingList(long bookId, int quantity) {
        var book = bookRepository.findById(bookId).orElseThrow();
        var waitingListEntries = book.getWaitingListEntries();
        if (waitingListEntries.isEmpty()) {
            return List.of();
        }
        var reservations = new ArrayList<WaitingListService.WaitingListReservation>();
        var candidates = waitingListEntries.stream().filter(entry -> !entry.isHasBeenNotified()).limit(quantity).toList();
        var maxReservations = Math.min(quantity, candidates.size());
        // If the user in the queue lends the book, should he receive it?
        for (var i = 0; i < maxReservations; i++) {
            var candidate = candidates.get(i);
            var userName = candidate.getUser().getUsername();
            candidate.setHasBeenNotified(true);
            reservations.add(new WaitingListService.WaitingListReservation(bookId, userName));
        }
        return reservations;
    }

    @Transactional
    public void resetHasBeenNotifiedIfPresent(long bookId, String userName) {
        waitingListRepository.findByEntityAndUser(bookId, userName).ifPresent(entry -> {
            entry.setHasBeenNotified(false);
        });
    }
}
