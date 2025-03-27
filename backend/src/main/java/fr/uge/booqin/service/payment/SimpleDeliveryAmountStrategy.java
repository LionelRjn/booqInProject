package fr.uge.booqin.service.payment;

import fr.uge.booqin.service.cart.CartService;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/// <summary>
/// The `SimpleDeliveryAmountStrategy` class is the default implementation of `AmountCalculationStrategy`
/// that calculates delivery costs based on a fixed price per item in the cart.
/// </summary>
@Service
@Primary
@AllArgsConstructor
public class SimpleDeliveryAmountStrategy implements AmountCalculationStrategy {
    private static final long DELIVERY_AMOUNT = 6L; // Fixed delivery amount per item in cents
    private final CartService cartService;

    /// <summary>
    /// Calculates the total delivery amount for a user's cart.
    /// </summary>
    @Override
    public long calculateAmount(String username) {
        return cartService.getUserCart(username).getItems().size() * DELIVERY_AMOUNT;
    }
}