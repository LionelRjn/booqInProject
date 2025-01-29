package fr.uge.jee.repository;

import fr.uge.jee.entity.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WaitingRepository extends CrudRepository<Waiting, Long> {
    List<Waiting> findAllByUser(User user);
    List<Waiting> findAllByBook(Book book);
}
