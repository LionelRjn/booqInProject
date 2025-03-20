package fr.uge.booqin.rest.authAndRegister;

import fr.uge.booqin.model.user.UserDetailsDTO;
import fr.uge.booqin.model.user.UserValidationDTO;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import jakarta.servlet.http.Cookie;
import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;


@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class AuthenticationRestController {

    private final UserService userService;
    private final UserValidationService userValidationService;
    private final JwtService jwtService;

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

    @PostMapping("/register")
    public ResponseEntity<UserDetailsDTO> registerUser(@Valid @RequestBody User user) {
        if (userService.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserDetailsDTO(0L,null,null,null, null,null,null,null));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username is already in use");
        }

        if (userService.findByMail(user.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new UserDetailsDTO(1L,null,null,null, null,null,null, null));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
        }

        userService.registerUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserDetailsDTO.from(user));
    }

    @PostMapping("/validation")
    public ResponseEntity<String> validateUser(@Valid @RequestBody UserValidationDTO userValidationDTO) {
        System.out.println(userValidationDTO.getCode());
        if (!userService.userValidations(userValidationDTO.getCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired code.");
        }
        userValidationService.registerValidationTime(userValidationDTO.getCode());
        return ResponseEntity.ok("User validated successfully");
    }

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
