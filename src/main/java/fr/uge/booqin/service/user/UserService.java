package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.User;

import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.repository.user.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@AllArgsConstructor
@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserValidationService userValidationService;



    public void registerUser(User user) {
        user.setPassword(passwordEncoder.encode("LePetitSelEnPlus" + user.getPassword()));
        user = userRepository.save(user);
        userValidationService.registerValidation(user);
    }

    public boolean authenticate(String username, String password) {
        return userRepository.findById(username)
                .map(user -> passwordEncoder.matches("LePetitSelEnPlus" + password, user.getPassword()))
                .orElse(false);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findById(username);
    }

    public Optional<User> findByMail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean userValidations(String validationCode) {
        var validation = userValidationService.findByCode(validationCode);
        if (validation == null || Instant.now().isAfter(validation.getExpiration())) {
            return false;
        }

        var userToValid = userRepository.findById(validation.getUser().getUsername()).orElseThrow(() -> new RuntimeException("Username introuvable"));
        System.out.println(userToValid.getUsername());
        userToValid.setActivated(true);
        userRepository.save(userToValid);
        return true;
    }
}
