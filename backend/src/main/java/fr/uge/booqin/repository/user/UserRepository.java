package fr.uge.booqin.repository.user;

import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {

    List<User> findByUsernameContainingIgnoreCase(String username);

    Optional<User> findByEmail(String mail);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.collections LEFT JOIN FETCH u.likedCollection WHERE u.username = :username")
    Optional<User> findByUsernameFetchCollections(String username);

    Optional<User> findByUsernameIgnoreCase(String username);

//    Optional<User> findByUsername(String username);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.likedCollection WHERE u.username = :username")
    Optional<User> findByUsernameFetchLikedCollection(String username);

    @Query("""
    SELECT u FROM User u
    LEFT JOIN FETCH u.followingUsers
    LEFT JOIN FETCH u.address
    WHERE u.username = :username
""")
    Optional<User> findByUsername(@Param("username") String username);


    @Query("""
    SELECT u FROM User u
    LEFT JOIN FETCH u.collections
    WHERE u.username = :username
""")
    Optional<User> findByUsernameWithCollection(@Param("username") String username);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.collections WHERE u.id = :id")
    Optional<User> findUserWithCollections(@Param("id") Long id);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.loansGiven WHERE u.id = :id")
    Optional<User> findUserWithLoan(@Param("id") Long id);


    @Query("SELECT lb.owner FROM LoanableBook lb WHERE lb.book.id = :bookId")
    Optional<User> findOwnerOfBook(@Param("bookId") Long bookId);

}
