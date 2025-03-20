package fr.uge.booqin.repository.vote;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionCommentVote;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookCollectionCommentVoteRepository extends CrudRepository<BookCollectionCommentVote, CompositeKeyUser> {
    Optional<BookCollectionCommentVote> findByUserAndEntity(User user, BookCollectionComment entity);
}


