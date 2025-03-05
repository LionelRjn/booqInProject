package fr.uge.booqin.model.user;

import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.List;

public record UserDetailsDTO(Long id, String username, String firstname, String lastname, String email, String password, List<UserFollow> followers, List<UserFollow> followingUser) {
    public static UserDetailsDTO from(User user) {
        System.out.println("DTO USER : " + user.getUsername());
        return new UserDetailsDTO(user.getId(), user.getUsername(), user.getFirstname(), user.getLastname(), user.getEmail(), user.getPassword(), user.getFollowers(), user.getFollowingUsers());
    }
}