package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/// <summary>
/// Service for managing loan statuses and associated notifications.
/// </summary>
/// <remarks>
/// This service periodically checks the status of borrowed books and sends
/// appropriate notifications when books remain in certain states for too long.
/// </remarks>
@Service
@PropertySource("classpath:messages.properties")
public class LoanStatusService {
    private final LoanableBookRepository loanableBookRepository;
    private final NotificationService notificationService;
    private final String bookStatusReminder;
    private final String bookReturnReminder;

    public LoanStatusService(LoanableBookRepository loanableBookRepository, NotificationService notificationService, @Value("${reminder.status.book.notification}") String bookStatusReminder, @Value("${reminder.return.book.notification}") String bookReturnReminder ) {
        this.loanableBookRepository = loanableBookRepository;
        this.notificationService = notificationService;
        this.bookStatusReminder = bookStatusReminder;
        this.bookReturnReminder = bookReturnReminder;
    }

    /// <summary>
    /// Checks for books in SHIPPING status for more than one week.
    /// </summary>
    @Transactional
    public void checkShippingStatusDuration() {
        Instant oneWeekAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        List<LoanableBook> delayedShippingBooks = loanableBookRepository.findBooksInStatusForMoreThanOneWeek(LoanableBook.Status.SHIPPING,oneWeekAgo);

        if (!delayedShippingBooks.isEmpty()) {
            delayedShippingBooks.forEach(book ->
              notificationService.saveNotification(new Notification(book.getCurrentLoan().getBorrower(), book.getBook().getId(),Notification.ResourceType.BOOK, Notification.NotificationType.BOOK_ACTIVITY, bookStatusReminder + " " + book.getBook().getTitle() )));
        }
    }

    /// <summary>
    /// Checks for books in LOANED status for more than one week.
    /// </summary>
    @Transactional
    public void checkLoanedStatusDuration() {
        Instant forWeekAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        List<LoanableBook> delayedShippingBooks = loanableBookRepository.findBooksInStatusForMoreThanOneWeek(LoanableBook.Status.LOANED, forWeekAgo);

        if (!delayedShippingBooks.isEmpty()) {
            delayedShippingBooks.forEach(book ->
              notificationService.saveNotification(new Notification(book.getCurrentLoan().getBorrower(), book.getBook().getId(),Notification.ResourceType.BOOK, Notification.NotificationType.BOOK_ACTIVITY, bookReturnReminder + " " + book.getBook().getTitle() )));
        }
    }
}