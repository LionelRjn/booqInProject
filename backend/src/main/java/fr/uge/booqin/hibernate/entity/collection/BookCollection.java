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

/// Represents a collection of books, which may be associated with a user or an author.
///
/// ## Fields
/// - `id`: The unique identifier of the collection.
/// - `title`: The title of the collection (required).
/// - `visible`: Indicates if the collection is publicly visible.
/// - `description`: An optional description of the collection.
/// - `createdAt`: The date the collection was created.
/// - `lastUpdated`: The date the collection was last updated.
/// - `upVotes` : The total number of up votes for the collection.
/// - `downVotes` : The total number of down votes for the collection.
/// - `comments`: A list of comments related to the collection.
/// - `followers`: A list of users following the collection.
/// - `user`: The user who owns the collection (may be `null` for author-based collections).
/// - `owner`: The user who owns the liked collection.
/// - `books`: A set of books contained in the collection.
/// - `version`: A version field for optimistic locking.
///
/// @see Book
@Entity
@Table(name = "Collections")
@Getter
@Setter
@NoArgsConstructor
public class BookCollection {

    @Id
    @GeneratedValue
    private Long id;
    @NotBlank(message = "{bookcollection.title.required}")
    private String title;
    private boolean visible;
    private String description;
    private LocalDate createdAt;
    private LocalDate lastUpdated;
    private int upVotes;
    private int downVotes;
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

    @Version
    private Long version;

    /// Creates a new `BookCollection` instance with the specified parameters.
    ///
    /// @param title The title of the collection (required).
    /// @param visible Whether the collection is public (required).
    /// @param description An optional description of the collection.
    /// @param books The initial set of books in the collection (required).
    public BookCollection(String title, boolean visible, String description, Set<Book> books) {
        this.title = Objects.requireNonNull(title);
        this.visible = visible;
        this.description = description; // can be null
        this.createdAt = LocalDate.now();
        this.lastUpdated = LocalDate.now();
        this.books = new HashSet<>(Objects.requireNonNull(books));
    }

    /// Adds a book to the collection.
    ///
    /// @param book The book to add.
    public void addBook(Book book) {
        books.add(book);
    }

    /// Adds multiple books to the collection.
    ///
    /// @param books The books to add.
    public void addBooks(List<Book> books) {
        this.books.addAll(books);
    }

    /// Removes a book from the collection.
    ///
    /// @param book The book to remove.
    public void removeBook(Book book) {
        books.remove(book);
    }

    /// Checks if the collection contains a book with the specified ID.
    ///
    /// @param bookId The ID of the book to check.
    /// @return true if a book with the given ID exists in the collection, false otherwise.
    public boolean containsBookWithId(Long bookId) {
        return books.stream().anyMatch(book -> book.getId().equals(bookId));
    }

    public boolean isLikedCollection(){
        return owner != null;
    }
}