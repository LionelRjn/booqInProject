package fr.uge.booqin.rest.user;

import fr.uge.booqin.model.book.BorrowingRequestsDetailsDTO;
import fr.uge.booqin.model.book.BorrowingRequestsResponseDTO;
import fr.uge.booqin.model.book.BorrowingsDetailsDTO;
import fr.uge.booqin.model.book.BorrowingsResponseDTO;
import fr.uge.booqin.model.user.BorrowingResponseDTO;
import fr.uge.booqin.model.user.UserDetailsWithCollectionsDTO;
import fr.uge.booqin.model.user.UserProfileDTO;
import fr.uge.booqin.model.user.UserResponseDTO;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/// <summary>
/// The `UserRestController` class is a REST controller responsible for handling user specific API requests.
/// </summary>
@AllArgsConstructor
@RestController
@RequestMapping("/api/v1")
public class UserRestController {
    private final UserService userService;
    private final UserFollowService userFollowService;

    /// <summary>
    /// Retrieves the details of the authenticated user.
    /// </summary>
    /// <returns>
    /// - A `ResponseEntity` containing the `UserDetailsDTO` if the user is authenticated.
    /// - A `ResponseEntity` with HTTP status `UNAUTHORIZED` if the user is not authenticated.
    /// </returns>
    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getUserDetails(Principal principal) {
        var userProfile = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("username not found"));
        var dto = new UserProfileDTO(userProfile.getId(), userProfile.getUsername(), userProfile.getFirstname(), userProfile.getLastname(), userProfile.getEmail(),  userProfile.getAddress());
        return ResponseEntity.ok(dto);

    }

    /// <summary>
    /// Retrieves the borrowing requests for the authenticated user.
    /// </summary>
    /// <exception cref="ResponseStatusException">
    /// Thrown with status `HttpStatus.UNAUTHORIZED` if the user is not authenticated.
    /// </exception>
    @GetMapping("/borrowing-requests")
    public BorrowingRequestsResponseDTO getBorrowingRequests(Principal principal) {
        return new BorrowingRequestsResponseDTO( userService.getBorrowingRequests(principal.getName()).stream().map(BorrowingRequestsDetailsDTO::from).toList());
    }

    /// <summary>
    /// Retrieves the borrowings for the authenticated user.
    /// </summary>
    /// <exception cref="ResponseStatusException">
    /// Thrown with status `HttpStatus.UNAUTHORIZED` if the user is not authenticated.
    /// </exception>
    @GetMapping("/borrowings")
    public BorrowingsResponseDTO getBorrowings(Principal principal) {
        return new BorrowingsResponseDTO( userService.getBorrowings(principal.getName()).stream().map(BorrowingsDetailsDTO::from).toList());
    }

    /// <summary>
    /// Retrieves details of a specific borrowing by its ID for the authenticated user.
    /// </summary>
    /// <param name="id">The ID of the borrowing to retrieve</param>
    /// <param name="principal">The authenticated user's principal object</param>
    /// <returns>A `BorrowingResponseDTO` containing the borrowing details</returns>
    /// <exception cref="ResponseStatusException">
    /// Thrown with status `HttpStatus.NOT_FOUND` if the borrowing doesn't exist or doesn't belong to the user.
    /// Thrown with status `HttpStatus.UNAUTHORIZED` if the user is not authenticated.
    /// </exception>
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/borrowings/{id}")
    public BorrowingResponseDTO getBorrowing(@PathVariable long id, Principal principal) {
        return BorrowingResponseDTO.from(userService.getUserBorrowing(id));
    }

    /// <summary>
    /// Retrieves user details including collections and follow status for a specific user.
    /// </summary>
    /// <param name="id">The ID of the user to retrieve</param>
    /// <param name="principal">The authenticated user's principal object (can be null)</param>
    /// <returns>
    /// - A `ResponseEntity` containing the `UserResponseDTO` with user details and follow status
    /// - A `ResponseEntity` with HTTP status `NOT_FOUND` if the user doesn't exist
    /// </returns>
    /// <remarks>
    /// The response includes information about whether the authenticated user is following the requested user,
    /// and appropriate follow button text. If the requested user is the same as the authenticated user,
    /// no follow button will be shown.
    /// </remarks>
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
