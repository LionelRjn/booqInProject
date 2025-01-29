package fr.uge.jee.repository;

import fr.uge.jee.entity.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoteCommentRepository extends CrudRepository<VoteComment, Long> {
    List<VoteComment> findAllByTarget(Comment comment);
    List<VoteComment> findAllByUser(User user);
    Optional<VoteComment> findByUserAndTarget(User user, Comment comment);
}