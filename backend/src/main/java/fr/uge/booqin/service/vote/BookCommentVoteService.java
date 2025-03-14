package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCommentVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.comment.BookCommentRepository;
import fr.uge.booqin.repository.vote.BookCommentVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@AllArgsConstructor
public class BookCommentVoteService {

    private final BookCommentVoteRepository bookCommentVoteRepository;
    private final BookCommentRepository bookCommentRepository;

    @Transactional
    public Map<String, Integer> vote(Long commentId, User user, VoteType voteType) {
        var comment = bookCommentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalStateException("book comment not found"));

        var existingVote = bookCommentVoteRepository.findByUserAndEntity(user, comment);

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
            }
        } else {
            // nouveau vote
            bookCommentVoteRepository.save(new BookCommentVote(user, comment, voteType));

            if (voteType == VoteType.UPVOTE) {
                comment.setUpvotes(comment.getUpvotes() + 1);
            } else {
                comment.setDownvotes(comment.getDownvotes() + 1);
            }
        }
        bookCommentRepository.save(comment);

//        var upvotes = bookCommentVoteRepository.countByEntityAndVoteType(comment, VoteType.UPVOTE);
//        var downvotes = bookCommentVoteRepository.countByEntityAndVoteType(comment, VoteType.DOWNVOTE);

        var upvotes = comment.getUpvotes();
        var downvotes = comment.getDownvotes();
        return Map.of("upvotes", upvotes, "downvotes", downvotes);
    }
}