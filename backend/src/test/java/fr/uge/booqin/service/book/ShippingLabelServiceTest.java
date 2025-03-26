package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.repository.book.ShippingLabelRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ShippingLabelServiceTest {

    @Mock
    private ShippingLabelRepository shippingLabelRepository;

    @InjectMocks
    private ShippingLabelService shippingLabelService;

    @Test
    void testGetShippingLabel_Success() {
        long labelId = 1L;
        ShippingLabel shippingLabel = new ShippingLabel();
        shippingLabel.setId(labelId);

        when(shippingLabelRepository.findById(labelId)).thenReturn(Optional.of(shippingLabel));

        ShippingLabel result = shippingLabelService.getShippingLabel(labelId);

        assertNotNull(result);
        assertEquals(labelId, result.getId());
        verify(shippingLabelRepository, times(1)).findById(labelId);
    }

    @Test
    void testGetShippingLabel_NotFound() {
        long labelId = 1L;

        when(shippingLabelRepository.findById(labelId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shippingLabelService.getShippingLabel(labelId)
        );
        assertEquals("No Shipping Label found with id : " + labelId, exception.getMessage());
        verify(shippingLabelRepository, times(1)).findById(labelId);
    }
}