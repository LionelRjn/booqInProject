package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionCommentVote;
import fr.uge.booqin.hibernate.entity.vote.BookCommentVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.repository.comment.BookCollectionCommentRepository;
import fr.uge.booqin.repository.comment.BookCommentRepository;
import fr.uge.booqin.repository.vote.BookCollectionCommentVoteRepository;
import fr.uge.booqin.repository.vote.BookCommentVoteRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@AllArgsConstructor
public class BookCollectionCommentVoteService {

    private final BookCollectionCommentVoteRepository bookCollectionCommentVoteRepository;
    private final BookCollectionCommentRepository bookCollectionCommentRepository;

    @Transactional
    public Map<String, Integer> vote(Long commentId, User user, VoteType voteType) {
        var comment = bookCollectionCommentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalStateException("book collection comment not found"));

        var existingVote = bookCollectionCommentVoteRepository.findByUserAndEntity(user, comment);

        if (existingVote.isPresent()) {
            var vote = existingVote.get();

            if (vote.getVoteType() == voteType) {
                // Annulation du vote existant
                bookCollectionCommentVoteRepository.delete(vote);
                if (voteType == VoteType.UPVOTE) {
                    comment.setUpvotes(comment.getUpvotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    comment.setDownvotes(comment.getDownvotes() - 1);
                }
            } else {
                // Changement du vote
                vote.setVoteType(voteType);
                bookCollectionCommentVoteRepository.save(vote);

                if (voteType == VoteType.UPVOTE) {
                    comment.setUpvotes(comment.getUpvotes() + 1);
                    comment.setDownvotes(comment.getDownvotes() - 1);
                } else if (voteType == VoteType.DOWNVOTE) {
                    comment.setUpvotes(comment.getUpvotes() - 1);
                    comment.setDownvotes(comment.getDownvotes() + 1);
                }
            }
        } else {
            // Nouveau vote
            bookCollectionCommentVoteRepository.save(new BookCollectionCommentVote(user, comment, voteType));

            if (voteType == VoteType.UPVOTE) {
                comment.setUpvotes(comment.getUpvotes() + 1);
            } else {
                comment.setDownvotes(comment.getDownvotes() + 1);
            }
        }
        bookCollectionCommentRepository.save(comment);

        var upvotes = comment.getUpvotes();
        var downvotes = comment.getDownvotes();
        return Map.of("upvotes", upvotes, "downvotes", downvotes);
    }
}

