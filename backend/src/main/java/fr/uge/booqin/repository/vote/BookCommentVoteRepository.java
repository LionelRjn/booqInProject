package fr.uge.booqin.repository.vote;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionCommentVote;
import fr.uge.booqin.hibernate.entity.vote.BookCommentVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookCommentVoteRepository extends CrudRepository<BookCommentVote, CompositeKeyUser> {
    Optional<BookCommentVote> findByUserAndEntity(User user, BookComment entity);
    int countByEntityAndVoteType(BookComment entity, VoteType voteType);
    Optional<BookCommentVote> findByUserAndEntityId(User user, Long entityId);

    List<BookCommentVote> findByEntity(BookComment entity);
}