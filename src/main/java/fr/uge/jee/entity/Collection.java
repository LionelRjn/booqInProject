package fr.uge.jee.entity;
import javax.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
public class Collection {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private boolean visibility; // true = public, false = private
    private String description;
    private LocalDate createdAt;
    private LocalDate lastUpdated;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User user;
    
    @ManyToMany
    private List<Book> books;

    public Collection() {

    }

    public Collection(String name, boolean visibility, String description, LocalDate createdAt, LocalDate lastUpdated, User user, List<Book> books) {
        this.name = name;
        this.visibility = visibility;
        this.description = description;
        this.createdAt = createdAt;
        this.lastUpdated = lastUpdated;
        this.user = user;
        this.books = books;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isVisibility() {
        return visibility;
    }

    public void setVisibility(boolean visibility) {
        this.visibility = visibility;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Book> getBooks() {
        return books;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
    }
}