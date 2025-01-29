package fr.uge.jee.repository;

import fr.uge.jee.entity.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoteBookRepository extends CrudRepository<VoteBook, Long> {
    List<VoteBook> findAllByTarget(Book book);
    List<VoteBook> findAllByUser(User user);
    Optional<VoteBook> findByUserAndTarget(User user, Book book);
}