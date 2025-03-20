package fr.uge.booqin.hibernate.entity.comment;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionCommentVote;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class BookCollectionComment extends AbstractComment {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_id", nullable = false)
    private BookCollection collection;

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.REMOVE)
    private List<BookCollectionComment> replies = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private BookCollectionComment parentComment;

    private int upVotes;
    private int downVotes;

    @OneToMany(mappedBy = "entity", cascade = CascadeType.REMOVE)
    private List<BookCollectionCommentVote> votes = new ArrayList<>();

    public BookCollectionComment(User user, String content, BookCollection collection, BookCollectionComment parentComment) {
        super(user, content);
        this.collection = Objects.requireNonNull(collection);
        this.parentComment = parentComment;
    }
}