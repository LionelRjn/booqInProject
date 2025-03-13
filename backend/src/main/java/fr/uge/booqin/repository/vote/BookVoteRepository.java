package fr.uge.booqin.repository.vote;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.vote.BookVote;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/// Repository interface for managing {@link BookVote} entities.
/// This interface provides CRUD operations on book vote.
@Repository
public interface BookVoteRepository extends CrudRepository<BookVote, String>  {

    /// Finds all votes associated with a specific book.
    ///
    /// @param entity The book entity whose votes are being fetched.
    /// @return A list of votes for the specified book.
    List<BookVote> findByEntity(Book entity);
}

