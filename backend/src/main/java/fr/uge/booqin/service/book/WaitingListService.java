package fr.uge.booqin.service.book;

import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.WaitingListRepository;
import fr.uge.booqin.service.cart.ReservationService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class WaitingListService {
    private final ReservationService reservationService;
    private final WaitingListRepository waitingListRepository;
    private final WaitingListServiceWithFailure waitingListServiceWithFailure;
    private final BookRepository bookRepository;

    public void registerWaitingList(long bookId, String userName) {
        while (true) {
            if (waitingListRepository.findByEntityAndUser(bookId, userName).isPresent()) {
                return;
            }
            try {
                waitingListServiceWithFailure.registerWaitingList(bookId, userName);
                return;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    public void unregisterWaitingList(long bookId, String userName) {
        while (true) {
            if (waitingListRepository.findByEntityAndUser(bookId, userName).isEmpty()) {
                return;
            }
            try {
                waitingListServiceWithFailure.unregisterWaitingList(bookId, userName);
                return;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    public boolean isRegisteredInWaitingList(long bookId, String userName) {
        return waitingListRepository.findByEntityAndUser(bookId, userName).isPresent();
    }

    @Transactional
    public void resetAllHasBeenNotified(long bookId) {
        var book = bookRepository.findById(bookId).orElseThrow();
        book.getWaitingListEntries().forEach(waitingListEntry -> waitingListEntry.setHasBeenNotified(false));
    }
}
