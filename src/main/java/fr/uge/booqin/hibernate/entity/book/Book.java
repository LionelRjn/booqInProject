package fr.uge.booqin.hibernate.entity.book;

import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "Books")
@Getter
@Setter
@NoArgsConstructor
public class Book {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private String author;
    @Column(length = 13)
    private String isbn; // contains only numbers (10 or 13)
    private String description;
    private String edition;
    @Column(name = "published")
    private LocalDateTime publicationDate;
    @Column(name = "insertion")
    private LocalDateTime insertionDate;
    private byte[] image;
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    private List<BookComment> comments = new ArrayList<>();
    @ManyToMany(mappedBy = "books")
    private Set<Category> categories = new HashSet<>();
    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    @OrderBy("entity, joinedAt")
    private List<WaitingListEntry> entries = new ArrayList<>();
    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    private List<BookFollow> followers = new ArrayList<>();

    public Book(String name, String author, String description, String isbn, String edition, LocalDateTime publicationDate, byte[] image, Set<Category> categories) {
        this.name = Objects.requireNonNull(name);
        this.author = Objects.requireNonNull(author);
        this.description = description;
        this.isbn = isbn;
        this.edition = edition;
        this.publicationDate = publicationDate;
        this.insertionDate = LocalDateTime.now();
        this.image = image;
        this.categories = Objects.requireNonNull(categories);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book book)) {
            return false;
        }
        if (id == null) {
            return false;
        }
        return id.equals(book.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : super.hashCode();
    }
}