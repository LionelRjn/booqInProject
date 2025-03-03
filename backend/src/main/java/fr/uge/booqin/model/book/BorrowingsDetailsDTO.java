package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.model.user.UserDetailsDTO;

import java.time.LocalDateTime;

public record BorrowingsDetailsDTO(Long id, UserDetailsDTO owner, String bookName, Loan.LoanStatus loanStatus, Loan.PaymentType paymentType, LocalDateTime startDate, LocalDateTime endDate) {
    public static BorrowingsDetailsDTO from(Loan loan) {
        return new BorrowingsDetailsDTO(loan.getId(), UserDetailsDTO.from(loan.getOwner()), loan.getBook().getTitle(), loan.getStatus(), loan.getPaymentType(), loan.getStartDate(), loan.getEndDate());
    }
}
