package fr.uge.booqin.controller.book;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record BookInfos(
        @NotBlank(message = "{bookinfos.name.notblank}") String name,
        String authorFirstName,
        String authorLastName,
        String publisher,
        Integer publishedYear,
        String isbn,
        String description,
        byte[] cover,
        Set<String> categories) {

    public BookInfos() {
        this(null, null, null, null, null, null, null, null, null);
    }

}