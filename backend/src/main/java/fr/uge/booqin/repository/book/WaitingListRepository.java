package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.WaitingListEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WaitingListRepository extends JpaRepository<WaitingListEntry, CompositeKeyUser> {

    @Query("SELECT wle FROM WaitingListEntry wle WHERE wle.entity.id = :bookId AND wle.user.username = :userName")
    Optional<WaitingListEntry> findByEntityAndUser(long bookId, String userName);
}
