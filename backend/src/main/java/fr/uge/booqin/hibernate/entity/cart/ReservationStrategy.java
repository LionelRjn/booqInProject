package fr.uge.booqin.hibernate.entity.cart;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;

import java.time.LocalDateTime;

@FunctionalInterface
public interface ReservationStrategy {
    ReservationStrategy CART = (book, user) -> new Reservation(book, user, LocalDateTime.now().plusMinutes(20));
    ReservationStrategy WAITING_LIST = (book, user) -> new Reservation(book, user, LocalDateTime.now().plusHours(1));

    Reservation reserve(LoanableBook book, User user);
}
