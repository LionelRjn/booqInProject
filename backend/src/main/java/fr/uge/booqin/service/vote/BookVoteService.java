package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.vote.BookVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@AllArgsConstructor
@Service
public class BookVoteService {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookVoteRepository bookVoteRepository;

    @Transactional
    public void createOrUpdateVote(String username, Long bookId, VoteType voteType){
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("No user with username : " + username));

        var book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalStateException("No book with id : " + bookId));

        var existingVote = bookVoteRepository.findByUserAndEntity(user, book);

        if (existingVote.isPresent()) {
            if (existingVote.get().getVoteType() == voteType) {
                bookVoteRepository.delete(existingVote.get()); // annule le vote
            } else {
                existingVote.get().setVoteType(voteType); // change le vote
                bookVoteRepository.save(existingVote.get());
            }
        } else {
            bookVoteRepository.save(new BookVote(user, book, voteType)); // cree un vote
        }
    }

    public long upvoteCount(Book book){
        return bookVoteRepository.countByEntityAndVoteType(book, VoteType.UPVOTE);
    }

    public long downvoteCount(Book book){
        return bookVoteRepository.countByEntityAndVoteType(book, VoteType.DOWNVOTE);
    }

    @Transactional
    public Optional<VoteType> getUserVote(String username, Book book){
        var user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            var userVote = bookVoteRepository.findByUserAndEntity(user, book);
            return userVote.map(BookVote::getVoteType);
        }
        return Optional.empty();
    }
}
