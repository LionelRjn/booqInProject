package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.vote.BookCollectionVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.observer.BookNotificationObserver;
import fr.uge.booqin.observer.CollectionNotificationObserver;
import fr.uge.booqin.observer.UserBookNotificationObserver;
import fr.uge.booqin.observer.UserCollectionNotificationObserver;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookCollectionVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@AllArgsConstructor
@Service
public class BookCollectionVoteService {
    private final UserRepository userRepository;
    private final CollectionRepository collectionRepository;
    private final BookCollectionVoteRepository bookCollectionVoteRepository;
    private final CollectionNotificationObserver collectionNotificationObserver;
    private final UserCollectionNotificationObserver userCollectionNotificationObserver;

    @Transactional
    public void createOrUpdateVote(String username, Long collectionId, VoteType voteType) {
        var user = userRepository.findByUsernameFetchCollections(username)
                .orElseThrow(() -> new IllegalStateException("No user with username : " + username));

        var collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new IllegalStateException("No collection with id : " + collectionId));

        var existingVote = bookCollectionVoteRepository.findByUserAndEntity(user, collection);

        if (existingVote.isPresent()) {
            var vote = existingVote.get();

            if (vote.getVoteType() == voteType) {
                // annulation du vote
                bookCollectionVoteRepository.delete(vote);

                if (voteType == VoteType.UPVOTE) {
                    collection.setUpVotes(collection.getUpVotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    collection.setDownVotes(collection.getDownVotes() - 1);
                }
            } else {
                // changement du vote
                vote.setVoteType(voteType);
                bookCollectionVoteRepository.save(vote);

                if (voteType == VoteType.UPVOTE) {
                    collection.setUpVotes(collection.getUpVotes() + 1);
                    collection.setDownVotes(collection.getDownVotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    collection.setUpVotes(collection.getUpVotes() - 1);
                    collection.setDownVotes(collection.getDownVotes() + 1);
                }
            }
        } else {
            // nouveau vote
            bookCollectionVoteRepository.save(new BookCollectionVote(user, collection, voteType));

            if (voteType == VoteType.UPVOTE) {
                collection.setUpVotes(collection.getUpVotes() + 1);
            } else {
                collection.setDownVotes(collection.getDownVotes() + 1);
            }
        }
        collectionRepository.save(collection);
        collectionNotificationObserver.onVote(user,collection);
        userCollectionNotificationObserver.onVote(user,collection);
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
