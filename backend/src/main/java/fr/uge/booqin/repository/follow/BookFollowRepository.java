package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookFollowRepository extends CrudRepository<BookFollow, CompositeKeyUser> {

    List<BookFollow> findAllByUser(User user);

    boolean existsByUserAndEntityId(User follower, Long entityId);


    @Query("SELECT bf.entity FROM BookFollow bf LEFT JOIN FETCH bf.entity.author LEFT JOIN FETCH bf.entity.categories WHERE bf.user.username = :username")
    List<Book> findAllEntityByUser(@Param("username") String username); //LazyBase64BookDTO



    @Query("SELECT uf FROM BookFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
    List<BookFollow> findAllFollowingBooks(@Param("username") String username);

    @Query("SELECT uf FROM BookFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
    BookFollow findByUserAndEntity(@Param("username") String username, @Param("followed") Book followed);


}
