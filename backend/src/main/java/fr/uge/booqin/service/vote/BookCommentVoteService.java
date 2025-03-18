package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCommentVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.comment.BookCommentRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookCommentVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BookCommentVoteService {

    private final BookCommentVoteRepository bookCommentVoteRepository;
    private final BookCommentRepository bookCommentRepository;
    private final UserRepository userRepository;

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

    @Transactional
    public Map<String, Object> vote(Long commentId, User user, VoteType voteType) {
        var comment = bookCommentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalStateException("book comment not found"));

        var existingVote = bookCommentVoteRepository.findByUserAndEntity(user, comment);

        VoteType userVoteType = null; // par défaut, l'utilisateur n'a pas voté

        if (existingVote.isPresent()) {
            var vote = existingVote.get();

            if (vote.getVoteType() == voteType) {
                // annulation du vote existant
                bookCommentVoteRepository.delete(vote);
                if (voteType == VoteType.UPVOTE) {
                    comment.setUpvotes(comment.getUpvotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    comment.setDownvotes(comment.getDownvotes() - 1);
                }
                userVoteType = null;
            } else {
                // changement du vote
                vote.setVoteType(voteType);
                bookCommentVoteRepository.save(vote);

                if (voteType == VoteType.UPVOTE) {
                    comment.setUpvotes(comment.getUpvotes() + 1);
                    comment.setDownvotes(comment.getDownvotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    comment.setUpvotes(comment.getUpvotes() - 1);
                    comment.setDownvotes(comment.getDownvotes() + 1);
                }
                userVoteType = voteType;
            }
        } else {
            // nouveau vote
            bookCommentVoteRepository.save(new BookCommentVote(user, comment, voteType));

            if (voteType == VoteType.UPVOTE) {
                comment.setUpvotes(comment.getUpvotes() + 1);
            } else {
                comment.setDownvotes(comment.getDownvotes() + 1);
            }
            userVoteType = voteType;
        }
        bookCommentRepository.save(comment);

        var upvotes = comment.getUpvotes();
        var downvotes = comment.getDownvotes();

        var map = new HashMap<String, Object>();
        map.put("upvotes", upvotes);
        map.put("downvotes", downvotes);

        if (userVoteType != null) {
            map.put("userVote", userVoteType);
        }
        return map;
    }
}