package fr.uge.jee.repository;

import fr.uge.jee.entity.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowRepository extends CrudRepository<Borrow, Long> {
    List<Borrow> findAllByLender(User lender);
    List<Borrow> findAllByBorrower(User borrower);
    List<Borrow> findAllByStatus(String status);
}
