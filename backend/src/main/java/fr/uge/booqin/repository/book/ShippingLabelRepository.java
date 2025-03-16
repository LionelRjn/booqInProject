package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShippingLabelRepository extends CrudRepository<ShippingLabel, Long> {

    @Query("""
            select s from ShippingLabel s left join fetch s.lender l left join fetch s.recipient r left join fetch r.address
            left join fetch l.address
            """)
    Optional<ShippingLabel> findById(Long id);
}