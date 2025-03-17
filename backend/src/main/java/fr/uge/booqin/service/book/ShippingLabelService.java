package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.repository.book.ShippingLabelRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/// <summary>
/// The `ShippingLabelService` class is a service layer component responsible for managing
/// operations related to shipping labels.
/// </summary>
@Service
@AllArgsConstructor()
public class ShippingLabelService {

    private final ShippingLabelRepository shippingLabelRepository;

    /// <summary>
    /// Retrieves a shipping label by its ID.
    /// </summary>
    /// <exception cref="IllegalArgumentException">Thrown if no shipping label is found with the provided ID.</exception>
    public ShippingLabel getShippingLabel(long labelId) {
        return shippingLabelRepository.findById(labelId).orElseThrow(() -> new IllegalArgumentException("No Shipping Label found with id : " + labelId));
    }
}