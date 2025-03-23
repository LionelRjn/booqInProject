package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.vote.BookCollectionVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookCollectionVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@AllArgsConstructor
@Service
public class BookCollectionVoteService {
    private final UserRepository userRepository;
    private final CollectionRepository collectionRepository;
    private final BookCollectionVoteRepository bookCollectionVoteRepository;
    private final BookCollectionVoteServiceWithFailure bookCollectionVoteServiceWithFailure;

    public void vote(String username, Long bookId, VoteType voteType) {
        var retry=true;
        while(retry) {
            retry=false;
            try {
                bookCollectionVoteServiceWithFailure.vote(username, bookId, voteType);
            } catch (OptimisticLockingFailureException e){
                retry=true;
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
