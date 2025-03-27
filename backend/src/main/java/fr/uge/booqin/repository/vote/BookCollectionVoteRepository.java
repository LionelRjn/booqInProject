package fr.uge.booqin.repository.vote;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookCollectionVote;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookCollectionVoteRepository extends CrudRepository<BookCollectionVote, CompositeKeyUser> {
    Optional<BookCollectionVote> findByUserAndEntity(User user, BookCollection collection);
    Optional<BookCollectionVote> findByUserAndEntityId(User user, Long entityId);

    List<BookCollectionVote> findByEntity(BookCollection entity);
}
