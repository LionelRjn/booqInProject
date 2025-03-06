package fr.uge.booqin.hibernate.entity.collection;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "Collections")
@Getter
@Setter
@NoArgsConstructor
public class BookCollection {

    @Id
    @GeneratedValue
    private Long id;
    @NotBlank(message = "Titre obligatoire")
    private String title;
    private boolean visible;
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

    @OneToOne(mappedBy = "likedCollection")
    private User owner;
    
    @ManyToMany
    private Set<Book> books = new HashSet<>();

    public BookCollection(String title, boolean visible, String description, Set<Book> books) {
        this.title = Objects.requireNonNull(title);
        this.visible = visible;
        this.description = description; // can be null
        this.createdAt = LocalDate.now();
        this.lastUpdated = LocalDate.now();
        this.books = Objects.requireNonNull(books);
    }
}