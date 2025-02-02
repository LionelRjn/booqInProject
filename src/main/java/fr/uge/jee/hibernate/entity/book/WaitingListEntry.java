package fr.uge.jee.hibernate.entity.book;
import fr.uge.jee.hibernate.entity.CompositeKeyUser;
import fr.uge.jee.hibernate.entity.user.User;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@IdClass(CompositeKeyUser.class)
@Table(name = "Waiting_list")
public class WaitingListEntry {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private Book entity;
    
    private LocalDateTime joinedAt;

    public WaitingListEntry() {

    }

    public WaitingListEntry(User user, Book book) {
        this.user = Objects.requireNonNull(user);
        this.entity = Objects.requireNonNull(book);
        this.joinedAt = LocalDateTime.now();
    }
}