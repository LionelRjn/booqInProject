package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.book.ShippingLabelRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor()
public class ShippingLabelService {

    private final ShippingLabelRepository shippingLabelRepository;


    public ShippingLabel getShippingLabel(long labelId) {
        return shippingLabelRepository.findById(labelId).orElseThrow(() -> new IllegalArgumentException("No Shipping Label found with id : " + labelId));
    }
}