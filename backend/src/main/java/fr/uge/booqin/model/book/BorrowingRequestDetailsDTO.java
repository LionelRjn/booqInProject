package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.search.LazyBase64BookDTO;

import java.time.LocalDateTime;

public record BorrowingRequestDetailsDTO(Long id, User borrower, String bookName, Loan.LoanStatus loanStatus, Loan.PaymentType paymentType, LocalDateTime startDate, LocalDateTime endDate) {
    public static BorrowingRequestDetailsDTO from(Loan loan) {
        return new BorrowingRequestDetailsDTO(loan.getId(), loan.getBorrower(), loan.getBook().getTitle(), loan.getStatus(), loan.getPaymentType(), loan.getStartDate(), loan.getEndDate());
    }
}
