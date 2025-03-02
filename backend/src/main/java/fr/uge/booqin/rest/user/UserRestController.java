package fr.uge.booqin.rest.user;

import fr.uge.booqin.model.book.BorrowingRequestDetailsDTO;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BorrowingRequestsResponseDTO;
import fr.uge.booqin.model.user.UserDetailsDTO;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/// <summary>
/// The `UserRestController` class is a REST controller responsible for handling user specific API requests.
/// </summary>
@AllArgsConstructor
@RestController
@RequestMapping("/api/v1")
public class UserRestController {
    private final UserService userService;
    private final UserValidationService userValidationService;
    private final JwtService jwtService;

    /// <summary>
    /// Retrieves the details of the authenticated user.
    /// </summary>
    /// <returns>
    /// - A `ResponseEntity` containing the `UserDetailsDTO` if the user is authenticated.
    /// - A `ResponseEntity` with HTTP status `UNAUTHORIZED` if the user is not authenticated.
    /// </returns>
    @GetMapping("/profile")
    public ResponseEntity<UserDetailsDTO> getUserDetails(@AuthenticationPrincipal User user) {
        if (user != null) {
            return ResponseEntity.ok(UserDetailsDTO.from(user));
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
        return new BorrowingRequestsResponseDTO( userService.getBorrowingRequests(user.getUsername()).stream().map(BorrowingRequestDetailsDTO::from).toList());
    }
}
