package fr.uge.booqin.model.book;


public record BookResponseDTO(BookDetailsDTO book, String coverImage, boolean isFollowing, String followText) {}