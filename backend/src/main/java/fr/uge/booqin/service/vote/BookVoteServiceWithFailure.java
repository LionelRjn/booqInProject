package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.vote.BookVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
@Service
public class BookVoteServiceWithFailure {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookVoteRepository bookVoteRepository;
    private final CollectionRepository collectionRepository;

    @Transactional
    public Map<String, Object> vote(String username, Long bookId, VoteType voteType) {
        var user = userRepository.findByUsernameFetchCollections(username)
                .orElseThrow(() -> new IllegalStateException("No user with username : " + username));

        var book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalStateException("No book with id : " + bookId));

        var existingVote = bookVoteRepository.findByUserAndEntity(user, book);
        var likedCollection = collectionRepository.findByIdFetchBooks(user.getLikedCollection().getId())
                .orElseThrow(() -> new IllegalStateException("Liked collection not found"));

        VoteType userVoteType = null; // par défaut, l'utilisateur n'a pas voté

        if (existingVote.isPresent()) {
            var vote = existingVote.get();

            if (vote.getVoteType() == voteType) {
                // annulation du vote
                bookVoteRepository.delete(vote);
                likedCollection.getBooks().remove(book);

                if (voteType == VoteType.UPVOTE) {
                    book.setUpVotes(book.getUpVotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    book.setDownVotes(book.getDownVotes() - 1);
                }
                userVoteType = null;
            } else {
                // changement du vote
                vote.setVoteType(voteType);
                bookVoteRepository.save(vote);

                if (voteType == VoteType.UPVOTE) {
                    likedCollection.getBooks().add(book);
                    book.setUpVotes(book.getUpVotes() + 1);
                    book.setDownVotes(book.getDownVotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    likedCollection.getBooks().remove(book);
                    book.setUpVotes(book.getUpVotes() - 1);
                    book.setDownVotes(book.getDownVotes() + 1);
                }
                userVoteType = voteType;
            }
        } else {
            // nouveau vote
            bookVoteRepository.save(new BookVote(user, book, voteType));

            if (voteType == VoteType.UPVOTE) {
                likedCollection.getBooks().add(book);
                book.setUpVotes(book.getUpVotes() + 1);
            } else {
                book.setDownVotes(book.getDownVotes() + 1);
            }
            userVoteType = voteType;
        }
        bookRepository.save(book);
        collectionRepository.save(likedCollection);

        var upVotes = book.getUpVotes();
        var downVotes = book.getDownVotes();

        var map = new HashMap<String, Object>();
        map.put("upVotes", upVotes);
        map.put("downVotes", downVotes);

        if (userVoteType != null) {
            map.put("userVote", userVoteType);
        }
        return map;
    }
}
