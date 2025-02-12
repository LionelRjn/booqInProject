package fr.uge.booqin.hibernate.entity.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST})
    private Author author;
    @Column(length = 13)
    private String isbn; // contains only numbers (ISBN-10, ISBN-13), possibly '0' in front
    private String description;
    private String publisher;
    private int publishedYear;
    private int pagesCount;
    @Column(name = "insertion")
    private LocalDateTime insertionDate;
    @Lob
    private byte[] cover;
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    private List<BookComment> comments = new ArrayList<>();
    @ManyToMany(mappedBy = "books", cascade = {CascadeType.PERSIST})
    private Set<Category> categories = new HashSet<>();
    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    @OrderBy("entity, joinedAt")
    private List<WaitingListEntry> entries = new ArrayList<>();
    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    private List<BookFollow> followers = new ArrayList<>();

    public Book(String name, Author author, String description, String isbn, String publisher, int publishedYear, int pagesCount, byte[] cover, Set<Category> categories) {
        this.name = Objects.requireNonNull(name);
        this.author = Objects.requireNonNull(author);
        this.description = description;
        this.isbn = isbn;
        this.publisher = Objects.requireNonNull(publisher);
        this.publishedYear = publishedYear;
        this.pagesCount = pagesCount;
        this.insertionDate = LocalDateTime.now();
        this.cover = cover;
        this.categories = Set.copyOf(Objects.requireNonNull(categories));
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