package fr.uge.booqin.service.payment;

import fr.uge.booqin.service.cart.CartService;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
@AllArgsConstructor
public class SimpleDeliveryAmountStrategy implements AmountCalculationStrategy {
    private static final long DELIVERY_AMOUNT = 6L;
    private final CartService cartService;

    @Override
    public long calculateAmount(String username) {
        return cartService.getUserCart(username).getItems().size() * DELIVERY_AMOUNT;
    }
}
