package fr.uge.booqin.model.book;


import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.user.Address;

public record ShippingLabelDetailsDTO(String lenderUsername, Address lenderAddress, String recipientUsername, Address recipientAddress) {
    public static ShippingLabelDetailsDTO from(ShippingLabel shippingLabel) {
        return new ShippingLabelDetailsDTO(shippingLabel.getLender().getUsername(), shippingLabel.getLender().getAddress(), shippingLabel.getRecipient().getUsername(), shippingLabel.getRecipient().getAddress());
    }
}