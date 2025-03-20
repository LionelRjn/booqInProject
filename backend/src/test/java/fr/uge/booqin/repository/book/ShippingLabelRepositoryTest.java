package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.user.Address;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ShippingLabelRepositoryTest {

    @Autowired
    private ShippingLabelRepository shippingLabelRepository;

    @Autowired
    private TestEntityManager em;

    @Test
    void testFindById_WithAssociations() {
        var lenderAddress = em.persist(new Address(3, "Rue Gustave Eiffel", 75018, "Paris", Address.Country.FRANCE));
        var lender = MockUserUtils.withUsername("Sami");
        lender.setAddress(lenderAddress);
        lender = em.persist(lender);


        var recipientAddress = em.persist(new Address(3, "Rue Gustave Eiffel", 69, "Lyon", Address.Country.FRANCE));
        var recipient = MockUserUtils.withUsername("Lionel");
        recipient.setAddress(recipientAddress);
        recipient = em.persist(recipient);

        ShippingLabel shippingLabel = em.persist(new ShippingLabel(lender, recipient));
        em.flush();

        var foundShippingLabel = shippingLabelRepository.findById(shippingLabel.getId());

        assertTrue(foundShippingLabel.isPresent());
        assertEquals(lender.getUsername(), foundShippingLabel.get().getLender().getUsername());
        assertEquals(recipient.getUsername(), foundShippingLabel.get().getRecipient().getUsername());
        assertEquals("Paris", foundShippingLabel.get().getLender().getAddress().getCity());
        assertEquals("Lyon", foundShippingLabel.get().getRecipient().getAddress().getCity());
    }

    @Test
    void testFindById_NotFound() {
        long nonExistentId = 999L;

        var foundShippingLabel = shippingLabelRepository.findById(nonExistentId);

        assertFalse(foundShippingLabel.isPresent());
    }
}
