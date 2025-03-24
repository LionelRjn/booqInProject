package fr.uge.booqin.hibernate.entity.cart;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Reservations")
@Getter
@Setter
@NoArgsConstructor
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    private LoanableBook book;

    private LocalDateTime expiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @Version
    private Long version;

    public Reservation(LoanableBook book, User user) {
        this.book = book;
        this.user = user;
        this.expiresAt = LocalDateTime.now().plusMinutes(20); // TODO Makes expirationDelay come from .env maybe ?
    }
}
