package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.search.LazyBase64BookDTO;
import fr.uge.booqin.model.user.UserDetailsDTO;

import java.time.LocalDateTime;

public record BorrowingRequestDetailsDTO(Long id, UserDetailsDTO owner, String bookName, Loan.LoanStatus loanStatus, Loan.PaymentType paymentType, LocalDateTime startDate, LocalDateTime endDate) {
    public static BorrowingRequestDetailsDTO from(Loan loan) {
        return new BorrowingRequestDetailsDTO(loan.getId(), UserDetailsDTO.from(loan.getOwner()), loan.getBook().getTitle(), loan.getStatus(), loan.getPaymentType(), loan.getStartDate(), loan.getEndDate());
    }
}
