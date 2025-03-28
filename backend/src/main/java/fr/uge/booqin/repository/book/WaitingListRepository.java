package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.WaitingListEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/// Repository interface for managing {@link WaitingListEntry} entities.
@Repository
public interface WaitingListRepository extends JpaRepository<WaitingListEntry, CompositeKeyUser> {

    /// Retrieves a waiting list entry for the given book ID and username.
    ///
    /// @param bookId the ID of the book
    /// @param userName the username of the user
    /// @return an `Optional` containing the `WaitingListEntry` if it exists, otherwise empty
    @Query("SELECT wle FROM WaitingListEntry wle WHERE wle.entity.id = :bookId AND wle.user.username = :userName")
    Optional<WaitingListEntry> findByEntityAndUser(long bookId, String userName);
}
