package fr.uge.booqin.model.user;

import fr.uge.booqin.hibernate.entity.book.Loan;

import java.time.LocalDateTime;

public record BorrowingResponseDTO(Long id, UserDetailsDTO borrower, UserDetailsDTO lender, LocalDateTime startDate,
                                   LocalDateTime endDate, BookBorrowingResponseDTO book) {
    public static BorrowingResponseDTO from(Loan b) {
        return new BorrowingResponseDTO(b.getId(), UserDetailsDTO.from(b.getBorrower()), UserDetailsDTO.from(b.getOwner()),
                b.getStartDate(), b.getEndDate(), BookBorrowingResponseDTO.from(b.getLoanableBook().getBook()));
    }
}
