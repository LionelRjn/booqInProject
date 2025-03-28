package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.BookFollowRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.BookService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/// <summary>
/// The `BookFollowService` class provides business logic for managing book follow relationships.
/// </summary>
@AllArgsConstructor
@Service
public class BookFollowService {

    private final BookService bookService;
    private BookFollowRepository bookFollowRepository;

    /// <summary>
    /// Subscribes a user to a book.
    /// </summary>
    @Transactional
    public void subscribe(User user, Book entity) {
        var bookFollow = new BookFollow();
        bookFollow.setUser(user);
        bookFollow.setEntity(entity);
        bookFollow.setFollowedAt(LocalDateTime.now());
        bookFollowRepository.save(bookFollow);
        user.setFollowingBooks(bookFollowRepository.findAllFollowingBooks(user.getUsername()));
        user.getFollowingBooks().add(bookFollow);
    }

    /// <summary>
    /// Unsubscribes a user from a book.
    /// </summary>
    @Transactional
    public void unsubscribe(User user, Book followed) {
        BookFollow bookFollow = bookFollowRepository.findByUserAndEntity(user.getUsername(), followed);
        if (bookFollow != null) {
            CompositeKeyUser id = new CompositeKeyUser(user.getId(), followed.getId());
            bookFollowRepository.deleteById(id);
            var followingBooks = bookFollowRepository.findAllFollowingBooks(user.getUsername());
            followingBooks.removeIf(uf -> uf.getEntity().equals(followed));
            user.setFollowingBooks(followingBooks);
        }
    }

    /// <summary>
    /// Checks if a user is following a specific book.
    /// </summary>
    public boolean isFollowing(User user, Long bookId) {
        return bookFollowRepository.existsByUserAndEntityId(user, bookId);
    }

    /// <summary>
    /// Retrieves all books that a user is following.
    /// </summary>
    public Set<Book> findFollows(User user) {
        return new HashSet<>(bookFollowRepository.findAllEntityByUser(user.getUsername()));
    }

    /// <summary>
    /// Toggles a user's follow status for a book (follows if not following, unfollows if already following).
    /// </summary>
    /// <exception cref="BookNotFoundException">Thrown if the specified book cannot be found.</exception>
    @Transactional
    public boolean subscribeOrUnsubscribeToBook(User user, Long bookId) {
        var book = bookService.findByIdFetchCategoriesAndAuthor(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        if (isFollowing(user, bookId)) {
            unsubscribe(user, book);
            return true;
        }
        subscribe(user, book);
        return false;
    }
}