package fr.uge.booqin.repository.vote;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// Repository interface for managing {@link BookVote} entities.
/// This interface provides CRUD operations on book vote.
@Repository
public interface BookVoteRepository extends CrudRepository<BookVote, CompositeKeyUser>  {
    long countByEntityAndVoteType(Book book, VoteType voteType);

    Optional<BookVote> findByUserAndEntity(User user, Book book);
    Optional<BookVote> findByUserAndEntityId(User user, Long entityId);

    /// Finds all votes associated with a specific book.
    ///
    /// @param entity The book entity whose votes are being fetched.
    /// @return A list of votes for the specified book.
    List<BookVote> findByEntity(Book entity);
}