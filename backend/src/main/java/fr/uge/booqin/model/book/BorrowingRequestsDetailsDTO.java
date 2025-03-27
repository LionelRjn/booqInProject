package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.PaymentType;
import fr.uge.booqin.model.user.UserDetailsDTO;

import java.time.LocalDateTime;

public record BorrowingRequestsDetailsDTO(Long id, UserDetailsDTO borrower, String bookName, PaymentType paymentType, LocalDateTime startDate, LocalDateTime endDate, Long shippingLabelId) {
    public static BorrowingRequestsDetailsDTO from(Loan loan) {
        return new BorrowingRequestsDetailsDTO(loan.getId(), UserDetailsDTO.from(loan.getBorrower()), loan.getBook().getTitle(), loan.getPaymentType(), loan.getStartDate(), loan.getEndDate(), loan.getShippingLabel().getId());
    }
}
