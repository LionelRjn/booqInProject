package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Category;

public record CategoryDetailsDTO(Long id, String name) {

    public static CategoryDetailsDTO from(Category category) {
        return new CategoryDetailsDTO(category.getId(), category.getName());
    }
}
