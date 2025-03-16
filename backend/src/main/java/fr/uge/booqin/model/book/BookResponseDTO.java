package fr.uge.booqin.model.book;


public record BookResponseDTO(BookDetailsDTO book, boolean isFollowing, String followText) {}