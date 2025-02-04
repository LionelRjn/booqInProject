package fr.uge.booqin.hibernate.entity.collection;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.user.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "Collections")
@Getter
@Setter
@NoArgsConstructor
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
    private Set<Book> books;

    public BookCollection(String name, boolean visibility, String description, Set<Book> books) {
        this.name = Objects.requireNonNull(name);
        this.visibility = visibility;
        this.description = description; // can be null
        this.createdAt = LocalDate.now();
        this.lastUpdated = LocalDate.now();
        this.books = Objects.requireNonNull(books);
    }
}