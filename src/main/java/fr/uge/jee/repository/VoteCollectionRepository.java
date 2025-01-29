package fr.uge.jee.repository;

import fr.uge.jee.entity.*;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoteCollectionRepository extends CrudRepository<VoteCollection, Long> {
    List<VoteCollection> findAllByTarget(Collection collection);
    List<VoteCollection> findAllByUser(User user);
    Optional<VoteCollection> findByUserAndTarget(User user, Collection collection);
}
