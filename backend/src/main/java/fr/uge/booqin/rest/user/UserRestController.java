package fr.uge.booqin.rest.user;

import fr.uge.booqin.model.book.*;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.collection.CollectionDTO;
import fr.uge.booqin.model.user.*;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import lombok.AllArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Optional;

/// <summary>
/// The `UserRestController` class is a REST controller responsible for handling user specific API requests.
/// </summary>
@AllArgsConstructor
@RestController
@RequestMapping("/api/v1")
public class UserRestController {
    private final UserService userService;
    private final UserValidationService userValidationService;
    private final UserFollowService userFollowService;
    private final JwtService jwtService;

    /// <summary>
    /// Retrieves the details of the authenticated user.
    /// </summary>
    /// <returns>
    /// - A `ResponseEntity` containing the `UserDetailsDTO` if the user is authenticated.
    /// - A `ResponseEntity` with HTTP status `UNAUTHORIZED` if the user is not authenticated.
    /// </returns>
    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getUserDetails(@AuthenticationPrincipal User user) {
        if (user != null) {
            var userProfile = userService.findByUsername(user.getUsername()).orElseThrow(() -> new UsernameNotFoundException("username not found"));
            var dto = new UserProfileDTO(userProfile.getId(), userProfile.getUsername(), userProfile.getFirstname(), userProfile.getLastname(), userProfile.getEmail(),  userProfile.getAddress());
            System.out.println(dto.toString());
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    /// <summary>
    /// Retrieves the borrowing requests for the authenticated user.
    /// </summary>
    /// <exception cref="ResponseStatusException">
    /// Thrown with status `HttpStatus.UNAUTHORIZED` if the user is not authenticated.
    /// </exception>
    @GetMapping("/borrowing-requests")
    public BorrowingRequestsResponseDTO getBorrowingRequests(@AuthenticationPrincipal User user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return new BorrowingRequestsResponseDTO( userService.getBorrowingRequests(user.getUsername()).stream().map(BorrowingRequestsDetailsDTO::from).toList());
    }

    /// <summary>
    /// Retrieves the borrowings for the authenticated user.
    /// </summary>
    /// <exception cref="ResponseStatusException">
    /// Thrown with status `HttpStatus.UNAUTHORIZED` if the user is not authenticated.
    /// </exception>
    @GetMapping("/borrowings")
    public BorrowingsResponseDTO getBorrowings(@AuthenticationPrincipal User user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return new BorrowingsResponseDTO( userService.getBorrowings(user.getUsername()).stream().map(BorrowingsDetailsDTO::from).toList());
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/borrowings/{id}")
    public BorrowingResponseDTO getBorrowing(@PathVariable long id, @AuthenticationPrincipal User user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }
        return BorrowingResponseDTO.from(userService.getUserBorrowing(id));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable long id, Principal principal) {
        boolean isFollowing = false;
        String followText = "S'abonner";
        var userDetails = userService.findById(id).orElseThrow(() -> new UsernameNotFoundException("username not found"));
        userDetails.setCollections(userService.findByUsernameFetchCollections(userDetails.getUsername()).orElseThrow().getCollections());
        if (principal != null) {
            var userSession = userService.findByUsername(principal.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            isFollowing = userFollowService.isFollowing(userSession, userDetails);
            followText = isFollowing ? "Se désabonner" : "S'abonner";
            followText = userSession.getUsername().equals(userDetails.getUsername()) ? "No Button" : followText;
            var dto = new UserResponseDTO(UserDetailsWithCollectionsDTO.from(userDetails),isFollowing, followText);
            return ResponseEntity.ok(dto);
        }

        var dto = new UserResponseDTO(UserDetailsWithCollectionsDTO.from(userDetails), isFollowing, followText);
        return ResponseEntity.ok(dto);
    }

}
