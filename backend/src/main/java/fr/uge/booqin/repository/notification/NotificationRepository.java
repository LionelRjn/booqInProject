package fr.uge.booqin.repository.notification;


import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface NotificationRepository extends CrudRepository<Notification, Long> {

    Set<Notification> findAllByUser(User user);
}
