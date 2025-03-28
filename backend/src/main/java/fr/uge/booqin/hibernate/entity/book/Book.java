package fr.uge.booqin.hibernate.entity.book;

import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

/// Represents a book entity in the database.
///
/// ## Table Mapping
/// - **Table Name**: `Books`
/// - **Primary Key**: `id` (auto-generated)
///
/// ## Fields
/// - `id` *(Long, primary key)*: The unique identifier of the book.
/// - `title` *(String, required, max 512 chars)*: The title of the book.
/// - `author` *(Author, required)*: The author of the book.
/// - `isbn10` *(String, optional, max 10 chars)*: The book's ISBN10.
/// - `isbn13` *(String, optional, max 13 chars)*: The book's ISBN13.
/// - `description` *(String, optional, max 2500 chars)*: A short description of the book.
/// - `publisher` *(String, required, max 255 chars)*: The name of the book's publisher.
/// - `publishedYear` *(int, required, min 1800, max 9999)*: The year the book was published.
/// - `pagesCount` *(int, required, min 1, max 10000)*: The total number of pages in the book.
/// - `upVotes` *(int, min 0)*: The total number of up votes for the book.
/// - `downVotes` *(int, min 0)*: The total number of down votes for the book.
/// - `insertionDate` *(LocalDateTime, auto-generated)*: The timestamp of when the book was added.
/// - `cover` *(byte[], optional)*: The book cover image stored as a byte array.
/// - `comments` *(List<BookComment>)*: The list of comments associated with the book.
/// - `categories` *(Set<Category>, required, min 1, max 20)*: The categories this book belongs to.
/// - `entries` *(List<WaitingListEntry>)*: The waiting list entries associated with this book.
/// - `followers` *(List<BookFollow>)*: The list of users following this book.
/// - `version`: The version field for optimistic locking.
///
/// @see Author
/// @see Category
/// @see BookComment
/// @see WaitingListEntry
/// @see BookFollow
@Entity
@Table(
        name = "Books",
        uniqueConstraints = {@UniqueConstraint(name = "unique_book", columnNames = {"title", "author_id", "publisher", "published_year"})}
)
@Getter
@Setter
@NoArgsConstructor
public class Book {
    /// Maximum title length allowed.
    public static final int MAX_TITLE_LENGTH = 512;

    /// Maximum publisher name length allowed.
    public static final int MAX_PUBLISHER_LENGTH = 255;

    /// Minimum published year allowed.
    public static final int MIN_PUBLISHED_YEAR = 1800;

    /// Maximum published year allowed.
    public static final int MAX_PUBLISHED_YEAR = 9999;

    /// Minimum pages count allowed.
    public static final int MIN_PAGES_COUNT = 1;

    /// Maximum pages count allowed.
    public static final int MAX_PAGES_COUNT = 10_000;

    /// Maximum book description length allowed.
    public static final int MAX_DESCRIPTION_LENGTH = 2500;

    /// The minimum number of categories a book must have.
    public static final int MIN_CATEGORY_NUMBER = 1;

    /// The maximum number of categories a book can have.
    public static final int MAX_CATEGORY_NUMBER = 20;

    /// The pattern corresponding to an ISBN-10 or nothing
    public static final String ISBN10_PATTERN = "\\d{9}[0-9X]|^$";

    /// The pattern corresponding to an ISBN-13 or nothing
    public static final String ISBN13_PATTERN = "\\d{13}|^$";

    @Id
    @GeneratedValue
    private Long id;

    @Column(length = MAX_TITLE_LENGTH)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST})
    private Author author;

    @Column(length = 10)
    private String isbn10; // contains 10 digits possibly '0' in front and 'X' at the end

    @Column(length = 13)
    private String isbn13; // contains only 13 digits

    @Column(length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Column(length = MAX_PUBLISHER_LENGTH)
    private String publisher;

    private int publishedYear;

    private int pagesCount;

    private int upVotes;
    private int downVotes;

    @Column(name = "insertion")
    private LocalDateTime insertionDate;

    @Lob
    private byte[] cover;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    private List<BookComment> comments = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST})
    private Set<Category> categories;

    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    @OrderBy("entity, joinedAt")
    private List<WaitingListEntry> waitingListEntries = new ArrayList<>();

    @OneToMany(mappedBy = "entity", cascade = CascadeType.ALL)
    private List<BookFollow> followers = new ArrayList<>();

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    private Set<LoanableBook> loanableBooks = new HashSet<>();

    @Version
    private Long version;

    /// Creates a new `Book` instance with the given attributes.
    ///
    /// @param title The book's title (required).
    /// @param author The book's author (required).
    /// @param description The book's description (optional).
    /// @param isbn10 The book's ISBN10 (optional).
    /// @param isbn13 The book's ISBN13 (optional).
    /// @param publisher The book's publisher (required).
    /// @param publishedYear The year the book was published.
    /// @param pagesCount The number of pages in the book.
    /// @param cover The book's cover image as a byte array (optional).
    /// @throws NullPointerException if `title`, `author`, `publisher`, or `categories` are `null`.
    public Book(String title, Author author, String description, String isbn10, String isbn13, String publisher, int publishedYear, int pagesCount, byte[] cover) {
        this.title = Objects.requireNonNull(title).trim();
        this.author = Objects.requireNonNull(author);
        if (StringUtils.hasText(description)) {
            this.description = description;
        }
        if (StringUtils.hasText(isbn10)) {
            this.isbn10 = isbn10;
        }
        if (StringUtils.hasText(isbn13)) {
            this.isbn13 = isbn13;
        }
        this.publisher = Objects.requireNonNull(publisher).trim();
        this.publishedYear = publishedYear;
        this.pagesCount = pagesCount;
        this.insertionDate = LocalDateTime.now();
        this.cover = cover;
        this.categories = new HashSet<>();
    }

    /// Retrieves the book's cover image as a Base64-encoded string.
    ///
    /// @return A `String` representing the Base64-encoded cover image if a cover exists,
    ///         otherwise `null`.
    public String getCoverImageAsBase64() {
        return cover != null ? "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(cover) : null;
    }

    /// Determines equality based on the `id` field.
    ///
    /// @param o The object to compare.
    /// @return `true` if the objects are equal, otherwise `false`.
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

    /// Computes the hash code based on the `id` field.
    ///
    /// @return The hash code of the book.
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : super.hashCode();
    }

    /// Adds a set of categories to this book and ensures bidirectional mapping.
    ///
    /// @param categories The set of categories to add.
    public void addCategories(Set<Category> categories) {
        this.categories.addAll(categories);
        categories.forEach(category -> category.getBooks().add(this));
    }

    /// Removes a set of categories from this book and ensures bidirectional mapping.
    ///
    /// @param categories The set of categories to remove.
    public void removeCategories(Set<Category> categories) {
        this.categories.removeAll(categories);
        categories.forEach(category -> category.getBooks().remove(this));
    }

    public void addLoanableBooks(Set<LoanableBook> loanableBooks) {
        this.loanableBooks.addAll(loanableBooks);
    }

    public void removeLoanableBook(LoanableBook loanableBook) {
        this.loanableBooks.remove(loanableBook);
    }

    public void addWaitingListEntry(WaitingListEntry entry) {
        waitingListEntries.add(entry);
    }

    public void removeWaitingListEntry(WaitingListEntry entry) {
        waitingListEntries.remove(entry);
    }
}