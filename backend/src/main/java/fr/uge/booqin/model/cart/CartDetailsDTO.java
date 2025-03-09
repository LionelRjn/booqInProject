package fr.uge.booqin.model.cart;

import fr.uge.booqin.hibernate.entity.cart.Cart;

import java.util.Set;
import java.util.stream.Collectors;

public record CartDetailsDTO(Long id, Set<CartBookDetailsDTO> items) {

    public static CartDetailsDTO from(Cart cart) {
        return new CartDetailsDTO(cart.getId(), cart.getItems().stream().map(CartBookDetailsDTO::from).collect(Collectors.toSet()));
    }
}
