package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.service.notification.NotificationService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@PropertySource("classpath:messages.properties")
public class ShippingStatusService {
    private final LoanableBookRepository loanableBookRepository;
    private final NotificationService notificationService;
    private final String bookStatusReminder;

    public ShippingStatusService(LoanableBookRepository loanableBookRepository, NotificationService notificationService,@Value("${reminder.status.book.notification}") String bookStatusReminder ) {
        this.loanableBookRepository = loanableBookRepository;
        this.notificationService = notificationService;
        this.bookStatusReminder = bookStatusReminder;
    }

    @Transactional
    public void checkShippingStatusDuration() {
        Instant oneWeekAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        oneWeekAgo = Instant.now().minus(1, ChronoUnit.MINUTES);
        List<LoanableBook> delayedShippingBooks = loanableBookRepository.findBooksInShippingStatusForMoreThanOneWeek(oneWeekAgo);

        if (!delayedShippingBooks.isEmpty()) {
            delayedShippingBooks.forEach(book ->
              notificationService.saveNotification(new Notification(book.getCurrentLoan().getBorrower(), book.getBook().getId(),Notification.ResourceType.BOOK, Notification.NotificationType.BOOK_ACTIVITY, bookStatusReminder + " " + book.getBook().getTitle() )));
        }
    }
}