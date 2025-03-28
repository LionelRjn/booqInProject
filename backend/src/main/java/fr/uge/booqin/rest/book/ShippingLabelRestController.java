package fr.uge.booqin.rest.book;

import fr.uge.booqin.model.book.ShippingLabelDetailsDTO;
import fr.uge.booqin.service.book.ShippingLabelService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor()
public class ShippingLabelRestController {

    private final ShippingLabelService shippingLabelService;

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/shipping-label/{id}")
    public ShippingLabelDetailsDTO getShippingLabel(@PathVariable long id) {
        return ShippingLabelDetailsDTO.from(shippingLabelService.getShippingLabel(id));
    }

}
