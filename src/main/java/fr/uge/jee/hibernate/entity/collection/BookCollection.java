package fr.uge.jee.hibernate.entity.collection;

import fr.uge.jee.hibernate.entity.book.Book;
import fr.uge.jee.hibernate.entity.comment.BookCollectionComment;
import fr.uge.jee.hibernate.entity.follow.CollectionFollow;
import fr.uge.jee.hibernate.entity.user.User;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "Collections")
public class BookCollection {

    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private boolean visibility; // true = public, false = private
    private String description;
    private LocalDate createdAt;
    private LocalDate lastUpdated;
    @OneToMany(mappedBy = "collection", cascade = CascadeType.ALL)
    private List<BookCollectionComment> comments = new ArrayList<>();
    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    private List<CollectionFollow> followers = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToMany
    private List<Book> books;

    public BookCollection() {

    }

    public BookCollection(String name, boolean visibility, String description, List<Book> books) {
        this.name = Objects.requireNonNull(name);
        this.visibility = visibility;
        this.description = description; // can be null
        this.createdAt = LocalDate.now();
        this.lastUpdated = LocalDate.now();
        this.books = Objects.requireNonNull(books);
    }
}