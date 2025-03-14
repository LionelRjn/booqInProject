package fr.uge.booqin.hibernate.entity.comment;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;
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
public class BookComment extends AbstractComment {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @OneToMany(mappedBy = "parentComment")
    private List<BookComment> replies = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private BookComment parentComment;

    private int upvotes;
    private int downvotes;

    public BookComment(User user, String content, Book book, BookComment parentComment) {
        super(user, content);
        this.book = Objects.requireNonNull(book);
        this.parentComment = parentComment;
    }
}
