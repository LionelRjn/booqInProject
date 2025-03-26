package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.Objects;

public record LoanableBookDTO(
        long id,
        BookDTO book,
        UserDTO owner,
        LoanableBook.Status status,
        LoanDTO currentLoan,
        LoanableBook.Status nextStatus,
        boolean canChangeStatus
) {
    public record BookDTO(long id, String title, String cover) {}
    public record UserDTO(String username) {}
    public record LoanDTO(long id, UserDTO borrower) {}

    public enum CollectionPage { TO_LEND, BORROWED }

    public static LoanableBookDTO fromEntity(User currentUser, LoanableBook loanableBook, CollectionPage collectionPage) {
        Objects.requireNonNull(currentUser);
        Objects.requireNonNull(loanableBook);
        Objects.requireNonNull(collectionPage);

        var book = loanableBook.getBook();
        var cover = book.getCoverImageAsBase64();

        var currentLoan = loanableBook.getCurrentLoan();
        var owner = collectionPage == CollectionPage.TO_LEND ? currentUser.getUsername() : loanableBook.getOwner().getUsername();
        String borrower = null;
        if (currentLoan != null) {
            borrower = collectionPage == CollectionPage.TO_LEND ? loanableBook.getCurrentLoan().getBorrower().getUsername() : currentUser.getUsername();
        }
        var currentStatus = loanableBook.getStatus();
        return new LoanableBookDTO(
                loanableBook.getId(),
                new BookDTO(book.getId(), book.getTitle(), cover),
                new UserDTO(owner),
                loanableBook.getStatus(),
                currentLoan != null
                        ? new LoanDTO(currentLoan.getId(), new UserDTO(borrower))
                        : null,
                currentStatus.nextStatusValue(),
                collectionPage == CollectionPage.TO_LEND ? currentStatus.isOwnerTurnToChangeStatus() : currentStatus.isBorrowerTurnToChangeStatus()
        );
    }
}