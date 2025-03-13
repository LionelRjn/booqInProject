package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface CollectionFollowRepository extends CrudRepository<CollectionFollow, CompositeKeyUser> {

    List<CollectionFollow> findAllByUser(User user);

    boolean existsByUserAndEntity(User follower, BookCollection followed);

    @Query("SELECT bc FROM BookCollection bc " +
            "LEFT JOIN FETCH bc.followers f " +  // Charger les followers
            "LEFT JOIN FETCH f.user fu " +  // Charger les utilisateurs associés aux followers
            "JOIN FETCH bc.user u " +  // Charger l'utilisateur associé à la collection
            "JOIN CollectionFollow cf ON cf.entity = bc " +
            "JOIN cf.user cu " +  // Charger l'utilisateur qui suit la collection
            "WHERE cu.username = :username")
    List<BookCollection> findAllEntityByUser(@Param("username") String username);


    @Query("SELECT uf FROM CollectionFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
    List<CollectionFollow> findAllFollowingCollections(@Param("username") String username);

    @Query("SELECT uf FROM CollectionFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
    CollectionFollow findByUserAndEntity(@Param("username") String username, @Param("followed") BookCollection followed);



}
