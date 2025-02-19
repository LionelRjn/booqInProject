package fr.uge.booqin.hibernate.entity.book;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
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
    public static final int MAX_TITLE_LENGTH = 100;
    public static final int MAX_AUTHOR_NAME_LENGTH = 100;
    public static final int MAX_PUBLISHER_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;
    public static final int MAX_CATEGORY_NAME_LENGTH = 100;

    @Id
    @GeneratedValue
    private Long id;
    @Column(length = MAX_TITLE_LENGTH)
    private String title;
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST})
    private Author author;
    @Column(length = 13)
    private String isbn; // contains only numbers (ISBN-10, ISBN-13), possibly '0' in front
    @Column(length = MAX_DESCRIPTION_LENGTH)
    private String description;
    @Column(length = MAX_PUBLISHER_LENGTH)
    private String publisher;
    private int publishedYear;
    private int pagesCount;
    @Column(name = "insertion")
    private LocalDateTime insertionDate;

    @Lob
    private byte[] cover;

    @JsonIgnore
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    private List<BookComment> comments = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST})
    private Set<Category> categories = new HashSet<>();

    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    @OrderBy("entity, joinedAt")
    private List<WaitingListEntry> entries = new ArrayList<>();

    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    private List<BookFollow> followers = new ArrayList<>();

    public Book(String title, Author author, String description, String isbn, String publisher, int publishedYear, int pagesCount, byte[] cover, Set<Category> categories) {
        this.title = Objects.requireNonNull(title).trim();
        this.author = Objects.requireNonNull(author);
        if (description != null && !description.isEmpty()) {
            this.description = description.trim();
        }
        if (isbn != null && !isbn.isEmpty()) {
            this.isbn = isbn;
        }
        this.publisher = Objects.requireNonNull(publisher).trim();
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