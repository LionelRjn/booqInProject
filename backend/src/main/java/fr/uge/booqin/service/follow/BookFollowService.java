package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.BookFollowRepository;
import fr.uge.booqin.service.book.BookService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class BookFollowService {

    private final BookService bookService;
    private BookFollowRepository bookFollowRepository;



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

    @Transactional
    public void unsubscribe(User user, Book followed) {
        BookFollow bookFollow = bookFollowRepository.findByUserAndEntity(user.getUsername(), followed);
        if (bookFollow != null) {
            CompositeKeyUser id = new CompositeKeyUser(user.getId(), followed.getId()); // Clé composite
            bookFollowRepository.deleteById(id);
            var followingBooks = bookFollowRepository.findAllFollowingBooks(user.getUsername());
            followingBooks.removeIf(uf -> uf.getEntity().equals(followed));
            user.setFollowingBooks(followingBooks);
        }
    }

    public boolean isFollowing(User user, Long bookId) {
        return bookFollowRepository.existsByUserAndEntityId(user, bookId);
    }


    @Transactional
    public Set<Book> findFollows(User user) {
        return new HashSet<>(bookFollowRepository.findAllEntityByUser(user.getUsername()));
    }

    @Transactional
    public boolean subscribeOrUnsubscribeToBook(User user, Long bookId) {
        var book = bookService.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));
        if (isFollowing(user, bookId)) {
            unsubscribe(user, book);
            return true;
        }
        subscribe(user, book);
        return false;
    }
}
