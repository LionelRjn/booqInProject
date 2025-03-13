package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor()
public class LoanableBookService {

    private final LoanableBookRepository loanableBookRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public List<LoanableBook> retrieveAllAvailableLoanableBooks(Long bookId) {
        return loanableBookRepository.findAllAvailableLoanableBook(bookId).stream()
                .filter(l -> {
                    var res = reservationRepository.findReservationByBook(l);
                    return l.isLoanable() && (res.isEmpty() ||
                            res.get().getExpiresAt().isBefore(LocalDateTime.now())); // If so reservation collection will take place in few time and delete it so counts it as empty !
                }).toList();
    }
}