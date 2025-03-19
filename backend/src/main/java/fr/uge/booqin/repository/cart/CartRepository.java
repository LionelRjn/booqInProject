package fr.uge.booqin.repository.cart;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Cart;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// <summary>
/// The `CartRepository` interface is a Spring Data repository responsible for managing
/// database operations related to shopping carts.
/// </summary>
@Repository
public interface CartRepository extends CrudRepository<Cart, Long> {

    /// <summary>
    /// Retrieves the cart associated with a specific owner by their ID.
    /// The query fetches the cart along with its owner and items (fetching items' books also) in a single query.
    /// </summary>
    /// <param name="ownerId">The ID of the cart owner. Must not be null.</param>
    /// <returns>
    /// An `Optional<Cart>` containing the cart if found, otherwise empty.
    /// </returns>
    @Query("Select c from Cart c LEFT join fetch c.owner LEFT join fetch c.items i left join fetch i.book where c.owner.id = :ownerId")
    Optional<Cart> findOwnerCart(Long ownerId);

    List<Cart> findAllByItemsContaining(LoanableBook loanableBook);
}