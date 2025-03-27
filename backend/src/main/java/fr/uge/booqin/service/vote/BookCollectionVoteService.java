package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.vote.BookCollectionVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.observer.BookNotificationObserver;
import fr.uge.booqin.observer.CollectionNotificationObserver;
import fr.uge.booqin.observer.UserBookNotificationObserver;
import fr.uge.booqin.observer.UserCollectionNotificationObserver;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookCollectionVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@AllArgsConstructor
@Service
public class BookCollectionVoteService {
    private final UserRepository userRepository;
    private final CollectionRepository collectionRepository;
    private final BookCollectionVoteRepository bookCollectionVoteRepository;
    private final BookCollectionVoteServiceWithFailure bookCollectionVoteServiceWithFailure;
    private final CollectionNotificationObserver collectionNotificationObserver;
    private final UserCollectionNotificationObserver userCollectionNotificationObserver;

    public Map<String, Object> vote(String username, Long bookId, VoteType voteType) {
        var user = userRepository.findByUsername(username).orElseThrow();
        var collection = collectionRepository.findById(bookId).orElseThrow();
        while (true) {
            try {
                var map = bookCollectionVoteServiceWithFailure.vote(username, bookId, voteType);
                collectionNotificationObserver.onVote(user,collection);
                userCollectionNotificationObserver.onVote(user,collection);
                return map;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }



    @Transactional
    public Optional<VoteType> getUserVote(String username, Long collectionId){
        var user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            var userVote = bookCollectionVoteRepository.findByUserAndEntityId(user, collectionId);
            return userVote.map(BookCollectionVote::getVoteType);
        }
        return Optional.empty();
    }
}
