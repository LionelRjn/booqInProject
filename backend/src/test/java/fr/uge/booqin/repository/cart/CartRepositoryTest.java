package fr.uge.booqin.repository.cart;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.cart.Cart;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CartRepositoryTest {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void testFindOwnerCart() {
        User owner = entityManager.persist(MockUserUtils.withUsername("Yann"));

        Cart cart = new Cart();
        cart.setOwner(owner);
        Book book1 = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        Book book2 = entityManager.persist(MockBookUtils.fromName("C# Programming"));
        cart.setItems(Set.of(book1, book2));

        cart = entityManager.persist(cart);
        entityManager.flush();

        Optional<Cart> foundCart = cartRepository.findOwnerCart(owner.getId());

        assertTrue(foundCart.isPresent());
        assertEquals(cart.getId(), foundCart.get().getId());
        assertEquals(owner.getId(), foundCart.get().getOwner().getId());
        assertEquals(2, foundCart.get().getItems().size());
        assertTrue(foundCart.get().getItems().containsAll(Set.of(book1, book2)));
    }

    @Test
    void testFindOwnerCart_NotFound() {
        Optional<Cart> foundCart = cartRepository.findOwnerCart(0L);

        assertTrue(foundCart.isEmpty());
    }
}