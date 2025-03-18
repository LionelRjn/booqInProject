package fr.uge.booqin.model.follow;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.List;

public record FollowUserDetailsDTO(Long id, String username, String firstname, String lastname, String email, @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password,
                                   List<UserFollow> followingUsers) {

    public static FollowUserDetailsDTO from(User user) {
        return new FollowUserDetailsDTO(
                user.getId(),
                user.getUsername(),
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getPassword(),
                user.getFollowingUsers()
        );
    }

}