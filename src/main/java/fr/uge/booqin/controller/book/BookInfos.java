package fr.uge.booqin.controller.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record BookInfos(
        @NotBlank(message = "{bookInfos.name.notBlank}") String name,
        @NotBlank(message = "{bookInfos.author.notBlank}") String author,
        String publisher,
        Integer publishedYear,
        String isbn,
        String description,
        byte[] cover,
        @NotEmpty(message = "{bookInfos.categories.notEmpty}") Set<String> categories) {

}