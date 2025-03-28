package fr.uge.booqin.model.collection;

import jakarta.validation.constraints.NotBlank;

public record CollectionInputDTO(
        @NotBlank String title,
        String description,
        boolean visible
) {}