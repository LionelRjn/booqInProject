package fr.uge.booqin.rest.authAndRegister;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.user.UserDetailsDTO;
import fr.uge.booqin.model.user.UserValidationDTO;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// REST Controller for authentication and registration endpoints.
///
/// Handles user authentication, registration, validation, and logout processes.
@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class AuthenticationRestController {

    private final UserService userService;
    private final UserValidationService userValidationService;
    private final JwtService jwtService;

    /// Authenticates a user and generates a JWT token.
    ///
    /// @param loginRequest DTO containing username/password
    /// @param response HTTP response to set the JWT cookie
    /// @return ResponseEntity<LoginResponseDTO> with:
    ///         - JWT token and success message (200 OK)
    ///         - Error message (401 Unauthorized if failed)
    /// @security Sets HttpOnly, Secure cookie with JWT
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> loginUser(@Valid @RequestBody UserDetailsDTO loginRequest, HttpServletResponse response) {
        System.out.println("authentification effectué");
        if (userService.authenticate(loginRequest.username(), loginRequest.password())) {
            var jwt = jwtService.generateJwt(loginRequest.username());
            Cookie cookie = new Cookie("JWT", jwt);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            response.addCookie(cookie);
            System.out.println("Ajout du cookie");
            return ResponseEntity.ok(new LoginResponseDTO(jwt, "Login successful"));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new LoginResponseDTO(null, "Incorrect username or password."));
    }

    /// Registers a new user account.
    ///
    /// @param user User entity to register
    /// @return ResponseEntity<UserDetailsDTO> with:
    ///         - UserDetailsDTO (201 Created if successful)
    ///         - Empty DTO with error status (400 Bad Request if failed):
    ///           * 0L = username already exists
    ///           * 1L = email already exists
    @PostMapping("/register")
    public ResponseEntity<UserDetailsDTO> registerUser(@Valid @RequestBody User user) {
        if (userService.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserDetailsDTO(0L,null,null,null,null,null));
        }

        if (userService.findByMail(user.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserDetailsDTO(1L,null,null,null,null, null));
        }

        userService.registerUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserDetailsDTO.from(user));
    }

    /// Validates a user account with a validation code.
    ///
    /// @param userValidationDTO DTO containing the validation code
    /// @return ResponseEntity<String> with:
    ///         - Success message (200 OK)
    ///         - Error message (400 Bad Request if code invalid/expired)
    @PostMapping("/validation")
    public ResponseEntity<String> validateUser(@Valid @RequestBody UserValidationDTO userValidationDTO) {
        System.out.println(userValidationDTO.getCode());
        if (!userService.userValidations(userValidationDTO.getCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired code.");
        }
        userValidationService.registerValidationTime(userValidationDTO.getCode());
        return ResponseEntity.ok("User validated successfully");
    }

    /// Logs out the user by invalidating the JWT cookie.
    ///
    /// @param response HTTP response to clear the JWT cookie
    /// @return ResponseEntity<String> with success message (200 OK)
    /// @security Clears JWT cookie
    @PostMapping("/logout")
    public ResponseEntity<String> logoutUser(HttpServletResponse response) {
        Cookie cookie = new Cookie("JWT", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return ResponseEntity.ok("Logged out successfully");
    }

    public record LoginResponseDTO(String token, String message) {}
}
