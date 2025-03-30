package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionCommentVote;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.comment.BookCollectionCommentRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookCollectionCommentVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BookCollectionCommentVoteService {

    private final BookCollectionCommentVoteRepository bookCollectionCommentVoteRepository;
    private final BookCollectionCommentRepository bookCollectionCommentRepository;
    private final UserRepository userRepository;
    private final BookCollectionCommentVoteServiceWithFailure bookCollectionCommentVoteServiceWithFailure;

    @Transactional
    public Optional<VoteType> getUserVote(String username, Long commentId){
        var user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            var userVote = bookCollectionCommentVoteRepository.findByUserAndEntityId(user, commentId);
            return userVote.map(BookCollectionCommentVote::getVoteType);
        }
        return Optional.empty();
    }

    @Transactional
    public Map<Long, VoteType> getUserVotesForComments(String username, List<BookCollectionComment> comments) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return comments.stream()
                .filter(Objects::nonNull)
                .map(comment -> {
                    var voteType = bookCollectionCommentVoteRepository.findByUserAndEntity(user, comment)
                            .map(BookCollectionCommentVote::getVoteType)
                            .orElse(null);

                    return voteType != null ? Map.entry(comment.getId(), voteType) : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public VoteResult vote(Long commentId, User user, VoteType voteType) {
        while (true) {
            try {
                return bookCollectionCommentVoteServiceWithFailure.vote(commentId, user, voteType);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}

