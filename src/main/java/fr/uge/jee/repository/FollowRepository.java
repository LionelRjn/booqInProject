package fr.uge.jee.repository;

import fr.uge.jee.entity.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends CrudRepository<Follow, Long> {
    List<Follow> findAllByFollower(User user);
    List<Follow> findAllByFollowedBook(Book book);
    List<Follow> findAllByFollowedCollection(Collection collection);
}
