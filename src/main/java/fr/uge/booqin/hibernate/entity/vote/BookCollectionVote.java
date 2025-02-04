package fr.uge.booqin.hibernate.entity.vote;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@IdClass(CompositeKeyUser.class)
@Getter
@Setter
@NoArgsConstructor
public class BookCollectionVote {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_id")
    private BookCollection entity;

    private VoteType voteType;

    public BookCollectionVote(User user, BookCollection collection, VoteType type) {
        this.user = Objects.requireNonNull(user);
        this.entity = Objects.requireNonNull(collection);
        this.voteType = Objects.requireNonNull(type);
    }

}
