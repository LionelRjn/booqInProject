package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.vote.BookVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.observer.BookNotificationObserver;
import fr.uge.booqin.observer.UserBookNotificationObserver;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@AllArgsConstructor
@Service
public class BookVoteService {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookVoteRepository bookVoteRepository;
    private final CollectionRepository collectionRepository;
    private final BookNotificationObserver bookNotificationObserver;
    private final UserBookNotificationObserver userCollectionNotificationObserver;
    private final BookVoteServiceWithFailure bookVoteServiceWithFailure;

    @Transactional
    public Map<String, Object> vote(String username, Long bookId, VoteType voteType) {
        var user = userRepository.findByUsername(username).orElseThrow();
        var book = bookRepository.findById(bookId).orElseThrow();
        while (true) {
            try {
                var map = bookVoteServiceWithFailure.vote(username, bookId, voteType);
                bookNotificationObserver.onVote(user, book);
                userCollectionNotificationObserver.onVote(user, book);
                return map;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }





    @Transactional
    public Optional<VoteType> getUserVote(String username, Long bookId){
        var user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            var userVote = bookVoteRepository.findByUserAndEntityId(user, bookId);
            return userVote.map(BookVote::getVoteType);
        }
        return Optional.empty();
    }

    @Transactional
    public void removeUpVoteIfBookRemovedFromLikedCollection(String username, Long collectionId, Long bookId) {
        var user = userRepository.findByUsernameFetchLikedCollection(username)
                .orElseThrow(() -> new IllegalStateException("No user with username: " + username));

        if (!collectionId.equals(user.getLikedCollection().getId())) {
            return;
        }

        var book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalStateException("No book with id: " + bookId));

        bookVoteRepository.findByUserAndEntity(user, book)
                .filter(vote -> vote.getVoteType() == VoteType.UPVOTE)
                .ifPresent(vote -> {bookVoteRepository.delete(vote);
                    book.setUpVotes(book.getUpVotes() - 1);
                    bookRepository.save(book);
                });
    }
}
