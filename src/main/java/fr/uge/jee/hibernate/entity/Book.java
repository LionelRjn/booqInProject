package fr.uge.jee.hibernate.entity;

import fr.uge.jee.hibernate.entity.comment.BookComment;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "Books")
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
    private List<BookComment> comments;

    public Book() {

    }

    public Book(String name, String author, String description, String isbn, String edition, LocalDateTime publicationDate, byte[] image) {
        this.name = name;
        this.author = author;
        this.description = description;
        this.isbn = isbn;
        this.edition = edition;
        this.publicationDate = publicationDate;
        this.insertionDate = LocalDateTime.now();
        this.image = image;
    }
}