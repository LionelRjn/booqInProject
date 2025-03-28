package fr.uge.booqin.hibernate.entity.book;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@IdClass(CompositeKeyUser.class)
@Table(name = "Waiting_list")
@Getter
@Setter
@NoArgsConstructor
public class WaitingListEntry {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book entity;
    
    private LocalDateTime joinedAt;

    private boolean hasBeenNotified;

    @Version
    private Long version;

    public WaitingListEntry(User user, Book book) {
        this.user = Objects.requireNonNull(user);
        this.entity = Objects.requireNonNull(book);
        this.joinedAt = LocalDateTime.now();
    }
}