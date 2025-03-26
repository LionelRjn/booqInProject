package fr.uge.booqin.repository.notification;


import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository for managing and querying notification data in the database.
 * This repository provides various methods for retrieving and managing notifications
 * for users, such as fetching notifications by user, filtering unread notifications,
 * and counting unread notifications.
 */
@Repository
public interface NotificationRepository extends CrudRepository<Notification, Long> {


    /**
     * Retrieves all notifications for a specific user, ordered by the creation date in descending order.
     *
     * @param user The user whose notifications are to be retrieved
     * @return A list of notifications for the given user, ordered by creation date (most recent first)
     */
    @Query("SELECT n FROM Notification n JOIN FETCH n.user WHERE n.user = :user ORDER BY n.createdAt DESC")
    List<Notification> findByUserOrderByCreatedAtDesc(@Param("user") User user);

    /**
     * Retrieves all unread notifications for a specific user, ordered by the creation date in descending order.
     *
     * @param user The user whose unread notifications are to be retrieved
     * @return A list of unread notifications for the given user, ordered by creation date (most recent first)
     */
    List<Notification> findByUserAndReadFalseOrderByCreatedAtDesc(User user);

    /**
     * Counts the number of unread notifications for a specific user.
     *
     * @param user The user whose unread notifications are to be counted
     * @return The number of unread notifications for the given user
     */
    long countByUserAndReadFalse(User user);
}
