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

/// Repository for managing notification data.
///
/// Provides methods for:
/// - Retrieving notifications by user
/// - Filtering unread notifications
/// - Counting unread notifications
///
/// Extends CrudRepository for basic CRUD operations.
@Repository
public interface NotificationRepository extends CrudRepository<Notification, Long> {


  /// Retrieves all notifications for a user sorted by creation date (newest first).
  ///
  /// @param user User whose notifications to retrieve
  /// @return List of notifications sorted by descending date
  /// @note Uses FETCH join for optimized loading
  @Query("SELECT n FROM Notification n JOIN FETCH n.user WHERE n.user = :user ORDER BY n.createdAt DESC")
  List<Notification> findByUserOrderByCreatedAtDesc(@Param("user") User user);

}
