package fr.uge.booqin.service.comment;

import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.observer.CollectionNotificationObserver;
import fr.uge.booqin.observer.UserCollectionNotificationObserver;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.comment.BookCollectionCommentRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class BookCollectionCommentService {
    private final BookCollectionCommentRepository bookCollectionCommentRepository;
    private final CollectionRepository collectionRepository;
    private final BookCollectionCommentServiceWithFailure bookCollectionCommentServiceWithFailure;
    private final UserCollectionNotificationObserver userCollectionActivityNotification;
    private final CollectionNotificationObserver collectionActivityNotification;

    public List<BookCollectionComment> getCommentsForCollection(Long collectionId) {
        return bookCollectionCommentRepository.findByCollectionIdAndParentCommentIsNull(collectionId);
    }

    public List<BookCollectionComment> getReplies(Long commentId) {
        return bookCollectionCommentRepository.findByParentCommentId(commentId);
    }

    @Transactional
    public BookCollectionComment addComment(Long collectionId, String content, Long parentCommentId, User user) {
        var collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new IllegalStateException("collection not found"));

        BookCollectionComment parentComment = null;
        if (parentCommentId != null) {
            parentComment = bookCollectionCommentRepository.findById(parentCommentId)
                    .orElseThrow(() -> new IllegalStateException("parent comment not found"));
        }

        var comment = new BookCollectionComment(user, content, collection, parentComment);
        var saved = bookCollectionCommentRepository.save(comment);
        userCollectionActivityNotification.onComment(user, collection);
        collectionActivityNotification.onComment(user, collection);
        return saved;
    }

    public boolean removeComment(long id) {
        while (true) {
            try {
                return bookCollectionCommentServiceWithFailure.removeComment(id);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}

