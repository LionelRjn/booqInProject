package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.vote.BookCollectionVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookCollectionVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
@Service
public class BookCollectionVoteServiceWithFailure {
    private final UserRepository userRepository;
    private final CollectionRepository collectionRepository;
    private final BookCollectionVoteRepository bookCollectionVoteRepository;

    @Transactional
    public Map<String, Object> vote(String username, Long collectionId, VoteType voteType) {
        var user = userRepository.findByUsernameFetchCollections(username)
                .orElseThrow(() -> new IllegalStateException("No user with username : " + username));

        var collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new IllegalStateException("No collection with id : " + collectionId));

        var existingVote = bookCollectionVoteRepository.findByUserAndEntity(user, collection);

        VoteType userVoteType = null; // par défaut, l'utilisateur n'a pas voté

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
                userVoteType = null;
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
                userVoteType = voteType;
            }
        } else {
            // nouveau vote
            bookCollectionVoteRepository.save(new BookCollectionVote(user, collection, voteType));

            if (voteType == VoteType.UPVOTE) {
                collection.setUpVotes(collection.getUpVotes() + 1);
            } else {
                collection.setDownVotes(collection.getDownVotes() + 1);
            }
            userVoteType = voteType;
        }
        collectionRepository.save(collection);

        var upVotes = collection.getUpVotes();
        var downVotes = collection.getDownVotes();

        var map = new HashMap<String, Object>();
        map.put("upVotes", upVotes);
        map.put("downVotes", downVotes);

        if (userVoteType != null) {
            map.put("userVote", userVoteType);
        }
        return map;
    }
}
