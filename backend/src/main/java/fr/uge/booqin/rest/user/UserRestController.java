package fr.uge.booqin.rest.user;

import fr.uge.booqin.model.user.UserDetailsDTO;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1")
public class UserRestController {
    private final UserService userService;
    private final UserValidationService userValidationService;
    private final JwtService jwtService;

    /**
     * Retrieves the authenticated user's details.
     *
     * @param user The authenticated user.
     * @return The user details or an unauthorized response.
     */
    @GetMapping("/profile")
    public ResponseEntity<UserDetailsDTO> getUserDetails(@AuthenticationPrincipal User user) {
        if (user != null) {
            return ResponseEntity.ok(UserDetailsDTO.from(user));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
