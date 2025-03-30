package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionCommentVote;
import fr.uge.booqin.hibernate.entity.vote.BookCommentVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.comment.BookCommentRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookCommentVoteRepository;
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
public class BookCommentVoteService {

    private final BookCommentVoteRepository bookCommentVoteRepository;
    private final BookCommentRepository bookCommentRepository;
    private final UserRepository userRepository;
    private final BookCommentVoteServiceWithFailure bookCommentVoteServiceWithFailure;

    @Transactional
    public Optional<VoteType> getUserVote(String username, Long commentId){
        var user = userRepository.findByUsername(username).orElse(null);
        if (user != null) {
            var userVote = bookCommentVoteRepository.findByUserAndEntityId(user, commentId);
            return userVote.map(BookCommentVote::getVoteType);
        }
        return Optional.empty();
    }

    @Transactional
    public Map<Long, VoteType> getUserVotesForComments(String username, List<BookComment> comments) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return comments.stream()
                .filter(Objects::nonNull)
                .map(comment -> {
                    var voteType = bookCommentVoteRepository.findByUserAndEntity(user, comment)
                            .map(BookCommentVote::getVoteType)
                            .orElse(null);

                    return voteType != null ? Map.entry(comment.getId(), voteType) : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public VoteResult vote(Long commentId, User user, VoteType voteType) {
        while (true) {
            try {
                return bookCommentVoteServiceWithFailure.vote(commentId, user, voteType);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}