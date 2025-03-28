package fr.uge.booqin.service.book;

import fr.uge.booqin.repository.book.WaitingListRepository;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class WaitingListService {
    private final WaitingListRepository waitingListRepository;
    private final WaitingListServiceWithFailure waitingListServiceWithFailure;

    public boolean toggleWaitingList(long bookId, String username) {
        if (isUserRegistered(bookId, username)) {
            unregisterWaitingList(bookId, username);
            return false;
        } else {
            registerWaitingList(bookId, username);
            return true;
        }
    }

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

    public boolean isUserRegistered(long bookId, String userName) {
        return waitingListRepository.findByEntityAndUser(bookId, userName).isPresent();
    }

    public record WaitingListReservation(long bookId, String userName) {

    }

    public List<WaitingListReservation> registerBooksToWaitingList(long bookId, int quantity) {
        while (true) {
            try {
                return waitingListServiceWithFailure.registerBooksToWaitingList(bookId, quantity);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    public void resetHasBeenNotifiedIfPresent(long bookId, String userName) {
        while (true) {
            try {
                waitingListServiceWithFailure.resetHasBeenNotifiedIfPresent(bookId, userName);
                return;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}
