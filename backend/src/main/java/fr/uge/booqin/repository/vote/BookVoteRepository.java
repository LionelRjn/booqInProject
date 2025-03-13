package fr.uge.booqin.repository.vote;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.vote.BookVote;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookVoteRepository extends CrudRepository<BookVote, String>  {

    List<BookVote> findByEntity(Book entity);
}
