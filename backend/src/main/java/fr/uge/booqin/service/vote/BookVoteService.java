package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.vote.BookVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@AllArgsConstructor
@Service
public class BookVoteService {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookVoteRepository bookVoteRepository;
    private final CollectionRepository collectionRepository;

    @Transactional
    public void createOrUpdateVote(String username, Long bookId, VoteType voteType) {
        var user = userRepository.findByUsernameFetchCollections(username)
                .orElseThrow(() -> new IllegalStateException("No user with username : " + username));

        var book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalStateException("No book with id : " + bookId));

        var existingVote = bookVoteRepository.findByUserAndEntity(user, book);
        var likedCollection = collectionRepository.findByIdFetchBooks(user.getLikedCollection().getId())
                .orElseThrow(() -> new IllegalStateException("Liked collection not found"));

        if (existingVote.isPresent()) {
            var vote = existingVote.get();

            if (vote.getVoteType() == voteType) {
                // annulation du vote
                bookVoteRepository.delete(vote);
                likedCollection.getBooks().remove(book);

                if (voteType == VoteType.UPVOTE) {
                    book.setUpVoteCount(book.getUpVoteCount() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    book.setDownVoteCount(book.getDownVoteCount() - 1);
                }
            } else {
                // changement du vote
                vote.setVoteType(voteType);
                bookVoteRepository.save(vote);

                if (voteType == VoteType.UPVOTE) {
                    likedCollection.getBooks().add(book);
                    book.setUpVoteCount(book.getUpVoteCount() + 1);
                    book.setDownVoteCount(book.getDownVoteCount() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    likedCollection.getBooks().remove(book);
                    book.setUpVoteCount(book.getUpVoteCount() - 1);
                    book.setDownVoteCount(book.getDownVoteCount() + 1);
                }
            }
        } else {
            // nouveau vote
            bookVoteRepository.save(new BookVote(user, book, voteType));

            if (voteType == VoteType.UPVOTE) {
                likedCollection.getBooks().add(book);
                book.setUpVoteCount(book.getUpVoteCount() + 1);
            } else {
                book.setDownVoteCount(book.getDownVoteCount() + 1);
            }
        }
        bookRepository.save(book);
        collectionRepository.save(likedCollection);
    }

//    public long upvoteCount(Book book){
//        return bookVoteRepository.countByEntityAndVoteType(book, VoteType.UPVOTE);
//    }
//
//    public long downvoteCount(Book book){
//        return bookVoteRepository.countByEntityAndVoteType(book, VoteType.DOWNVOTE);
//    }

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
                    book.setUpVoteCount(book.getUpVoteCount() - 1);
                    bookRepository.save(book);
                });
    }
}
