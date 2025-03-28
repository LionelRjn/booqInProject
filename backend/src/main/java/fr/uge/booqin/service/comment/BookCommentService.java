package fr.uge.booqin.service.comment;

import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.observer.BookNotificationObserver;
import fr.uge.booqin.observer.UserBookNotificationObserver;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.comment.BookCommentRepository;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class BookCommentService {
    private final BookCommentRepository bookCommentRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookCommentServiceWithFailure bookCommentServiceWithFailure;
    private final BookNotificationObserver bookNotificationObserver;
    private final UserBookNotificationObserver userBookNotificationObserver;

    public List<BookComment> getCommentsForBook(Long bookId) {
        return bookCommentRepository.findByBookIdAndParentCommentIsNull(bookId);
    }

    public List<BookComment> getReplies(Long commentId) {
        return bookCommentRepository.findByParentCommentId(commentId);
    }

    @Transactional
    public BookComment addComment(Long bookId, String content, Long parentCommentId, User user) {
        var book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalStateException("book not found"));

        BookComment parentComment = null;
        if (parentCommentId != null) {
            parentComment = bookCommentRepository.findById(parentCommentId)
                    .orElseThrow(() -> new IllegalStateException("parent comment not found"));
        }

        var comment = new BookComment(user, content, book, parentComment);
        var saved = bookCommentRepository.save(comment);
        bookNotificationObserver.onComment(user, book);
        userBookNotificationObserver.onComment(user, book);
        return saved;
    }

    public boolean removeComment(long id) {
        while (true) {
            try {
                return bookCommentServiceWithFailure.removeComment(id);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}