package fr.uge.jee.entity;
import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Book {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private String author;
    private String isbn;
    private String description;
    private String edition;
    private LocalDateTime datePublished;
    private LocalDateTime dateCreation;
    private String imageUrl;
}