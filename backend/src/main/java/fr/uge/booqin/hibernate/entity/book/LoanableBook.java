package fr.uge.booqin.hibernate.entity.book;

import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Loanable_Books")
@Getter
@Setter
@NoArgsConstructor
public class LoanableBook {

    public enum Status {
        LOANABLE, SHIPPING, LOANED, RETURNED_OR_NEED_TO_BE_RETURNED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;

    private Status status;

    public LoanableBook(Book book, User owner) {
        this.book = book;
        this.owner = owner;
        this.status = Status.LOANABLE;
    }
}
