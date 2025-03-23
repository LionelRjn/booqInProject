package fr.uge.booqin.model.user;


public record UserResponseDTO(UserDetailsWithCollectionsDTO user, boolean isFollowing, String followText) { }
