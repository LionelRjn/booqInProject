package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionCommentVote;
import fr.uge.booqin.hibernate.entity.vote.BookCommentVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.comment.BookCollectionCommentRepository;
import fr.uge.booqin.repository.comment.BookCommentRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.repository.vote.BookCollectionCommentVoteRepository;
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
public class BookCollectionCommentVoteService {

    private final BookCollectionCommentVoteRepository bookCollectionCommentVoteRepository;
    private final BookCollectionCommentRepository bookCollectionCommentRepository;
    private final UserRepository userRepository;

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

    @Transactional
    public Map<String, Object> vote(Long commentId, User user, VoteType voteType) {
        var comment = bookCollectionCommentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalStateException("book collection comment not found"));

        var existingVote = bookCollectionCommentVoteRepository.findByUserAndEntity(user, comment);

        VoteType userVoteType = null; // par défaut, l'utilisateur n'a pas voté

        if (existingVote.isPresent()) {
            var vote = existingVote.get();

            if (vote.getVoteType() == voteType) {
                // Annulation du vote existant
                bookCollectionCommentVoteRepository.delete(vote);
                if (voteType == VoteType.UPVOTE) {
                    comment.setUpVotes(comment.getUpVotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    comment.setDownVotes(comment.getDownVotes() - 1);
                }
                userVoteType = null;
            } else {
                // Changement du vote
                vote.setVoteType(voteType);
                bookCollectionCommentVoteRepository.save(vote);

                if (voteType == VoteType.UPVOTE) {
                    comment.setUpVotes(comment.getUpVotes() + 1);
                    comment.setDownVotes(comment.getDownVotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    comment.setUpVotes(comment.getUpVotes() - 1);
                    comment.setDownVotes(comment.getDownVotes() + 1);
                }
                userVoteType = voteType;
            }
        } else {
            // Nouveau vote
            bookCollectionCommentVoteRepository.save(new BookCollectionCommentVote(user, comment, voteType));

            if (voteType == VoteType.UPVOTE) {
                comment.setUpVotes(comment.getUpVotes() + 1);
            } else {
                comment.setDownVotes(comment.getDownVotes() + 1);
            }
            userVoteType = voteType;
        }
        bookCollectionCommentRepository.save(comment);

        var upVotes = comment.getUpVotes();
        var downVotes = comment.getDownVotes();

        var map = new HashMap<String, Object>();
        map.put("upVotes", upVotes);
        map.put("downVotes", downVotes);

        if (userVoteType != null) {
            map.put("userVote", userVoteType);
        }
        return map;
    }
}

