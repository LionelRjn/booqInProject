package fr.uge.booqin.model.user;


public record UserResponseDTO(UserDetailsWithCollectionsDTO book, boolean isFollowing, String followText) { }
