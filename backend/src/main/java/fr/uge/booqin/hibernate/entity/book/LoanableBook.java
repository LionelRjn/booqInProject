package fr.uge.booqin.hibernate.entity.book;

import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "Loanable_Books")
@Getter
@Setter
@NoArgsConstructor
public class LoanableBook {

    public enum Status {
        LOANABLE, SHIPPING, LOANED, RETURNED_OR_NEED_TO_BE_RETURNED;

        public Status nextStatusValue() {
            return switch (this) {
                case LOANABLE -> SHIPPING;
                case SHIPPING -> LOANED;
                case LOANED -> RETURNED_OR_NEED_TO_BE_RETURNED;
                case RETURNED_OR_NEED_TO_BE_RETURNED -> LOANABLE;
            };
        }

        public boolean isOwnerTurnToChangeStatus() {
            return switch(this) {
                case RETURNED_OR_NEED_TO_BE_RETURNED -> true;
                case SHIPPING, LOANED, LOANABLE -> false;
            };
        }

        public boolean isBorrowerTurnToChangeStatus() {
            if (this == LOANABLE) {
                return false;
            }
            return !isOwnerTurnToChangeStatus();
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;

    @OneToOne(fetch = FetchType.LAZY)
    private Loan currentLoan;

    private Status status;

    private Instant stateChangeDateTime ;

    public LoanableBook(Book book, User owner) {
        this.book = book;
        this.owner = owner;
        this.status = Status.LOANABLE;
    }

    /// Determines equality based on the `id` field.
    ///
    /// @param o The object to compare.
    /// @return `true` if the objects are equal, otherwise `false`.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LoanableBook loanableBook)) {
            return false;
        }
        if (id == null) {
            return false;
        }
        return id.equals(loanableBook.id);
    }

    /// Computes the hash code based on the `id` field.
    ///
    /// @return The hash code of the book.
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : super.hashCode();
    }

    public boolean isLoanable() {
        return status == Status.LOANABLE;
    }


}
