package fr.uge.jee.hibernate.entity.vote;

import fr.uge.jee.hibernate.entity.collection.BookCollection;
import fr.uge.jee.hibernate.entity.user.User;
import fr.uge.jee.hibernate.entity.CompositeKeyUser;

import javax.persistence.*;
import java.util.Objects;

@Entity
@IdClass(CompositeKeyUser.class)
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

    public BookCollectionVote() {

    }

    public BookCollectionVote(User user, BookCollection collection, VoteType type) {
        this.user = Objects.requireNonNull(user);
        this.entity = Objects.requireNonNull(collection);
        this.voteType = Objects.requireNonNull(type);
    }

}
