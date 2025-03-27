package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;


@PropertySource("classpath:messages.properties")
public abstract class AbstractActivityObserver<T> {
    protected final NotificationService notificationService;
    protected final String commentMessageTemplate;
    protected final String voteMessageTemplate;
    protected final UserFollowService userFollowService;

    protected AbstractActivityObserver(NotificationService notificationService,
                                       @Value("${observer.user.comment.notification.message}") String commentMessageTemplate,
                                       @Value("${observer.user.vote.notification.message}") String voteMessageTemplate, UserFollowService userFollowService) {
        this.notificationService = notificationService;
        this.commentMessageTemplate = commentMessageTemplate;
        this.voteMessageTemplate = voteMessageTemplate;
      this.userFollowService = userFollowService;
    }

    protected abstract String getResourceTitle(T resource);
    protected abstract Long getResourceId(T resource);
    protected abstract Notification.ResourceType getCommentResourceType();
    protected abstract Notification.ResourceType getVoteResourceType();

    protected void createAndSaveNotification(User user, T resource,
                                             Notification.ResourceType resourceType,
                                             String message) {
        var notification = new Notification(
          user,
          getResourceId(resource),
          resourceType,
          Notification.NotificationType.USER_ACTIVITY,
          message
        );
        notificationService.saveNotification(notification);
    }

    public void onComment(User user, T resource) {
        String message = String.format("%s %s %s",
          user.getUsername(),
          commentMessageTemplate,
          getResourceTitle(resource));
        createAndSaveNotification(user, resource, getCommentResourceType(), message);
    }

    public void onVote(User user, T resource) {
        String message = String.format("%s %s %s",
          user.getUsername(),
          voteMessageTemplate,
          getResourceTitle(resource));
        createAndSaveNotification(user, resource, getVoteResourceType(), message);
    }
}