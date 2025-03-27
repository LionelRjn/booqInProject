package fr.uge.booqin.observer;


import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;

@Service
public class UserCollectionNotificationObserver extends AbstractActivityObserver<BookCollection> implements UserCollectionNotification {
    
    public UserCollectionNotificationObserver(NotificationService notificationService,
                                              @Value("${observer.user.collection.comment.notification.message}") String commentMessageTemplate,
                                              @Value("${observer.user.collection.vote.notification.message}") String voteMessageTemplate,
                                              UserFollowService userFollowService) {
        super(notificationService, commentMessageTemplate, voteMessageTemplate, userFollowService);
    }

    @Override protected String getResourceTitle(BookCollection collection) { return collection.getTitle(); }
    @Override protected Long getResourceId(BookCollection collection) { return collection.getId(); }
    @Override protected Notification.ResourceType getCommentResourceType() { return Notification.ResourceType.COMMENT; }
    @Override protected Notification.ResourceType getVoteResourceType() { return Notification.ResourceType.USER; }


    @Override
    public void onComment(User user, BookCollection collection) {
        String message = MessageFormat.format(commentMessageTemplate, user.getUsername(), collection.getTitle());
        List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
        for (var follower : followers) {
            createAndSaveNotification(follower, collection, getCommentResourceType(), message);
        }

    }
    //List<User> followers = userFollowService.findAllUsersByEntity(userId);
    @Override
    public void onVote(User user, BookCollection collection) {
        String message = MessageFormat.format(voteMessageTemplate, user.getUsername(), collection.getTitle());
        List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
        for (var follower : followers) {
            createAndSaveNotification(follower, collection, getCommentResourceType(), message);
        }
    }
}