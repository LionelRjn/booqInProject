package fr.uge.booqin.repository.cart;

import fr.uge.booqin.hibernate.entity.cart.PaymentRecord;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface PaymentRecordRepository extends CrudRepository<PaymentRecord, Long> {

}