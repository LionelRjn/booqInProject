package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;

@Service
public class UserBookNotificationObserver extends AbstractActivityObserver<Book> implements UserBookNotification {

    public UserBookNotificationObserver(NotificationService notificationService,
                                        @Value("${observer.user.book.comment.notification.message}") String commentMessageTemplate,
                                        @Value("${observer.user.book.vote.notification.message}") String voteMessageTemplate,
                                        UserFollowService userFollowService) {
        super(notificationService, commentMessageTemplate, voteMessageTemplate, userFollowService);
    }

    @Override protected String getResourceTitle(Book book) { return book.getTitle(); }
    @Override protected Long getResourceId(Book book) { return book.getId(); }
    @Override protected Notification.ResourceType getCommentResourceType() { return Notification.ResourceType.COMMENT; }
    @Override protected Notification.ResourceType getVoteResourceType() { return Notification.ResourceType.USER; }


    @Override
    public void onComment(User user, Book book) {
        String message = MessageFormat.format(commentMessageTemplate, user.getUsername(), book.getTitle());
        List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
        for (var follower : followers) {
            createAndSaveNotification(follower, book, getCommentResourceType(), message);
        }

    }

    @Override
    public void onVote(User user, Book book) {
        String message = MessageFormat.format(voteMessageTemplate, user.getUsername(), book.getTitle());
        List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
        for (var follower : followers) {
            createAndSaveNotification(follower, book, getCommentResourceType(), message);
        }
    }
}