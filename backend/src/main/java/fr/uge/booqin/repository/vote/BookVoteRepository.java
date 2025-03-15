package fr.uge.booqin.repository.vote;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.BookVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookVoteRepository extends CrudRepository<BookVote, CompositeKeyUser>  {
    long countByEntityAndVoteType(Book book, VoteType voteType);

    Optional<BookVote> findByUserAndEntity(User user, Book book);
}
