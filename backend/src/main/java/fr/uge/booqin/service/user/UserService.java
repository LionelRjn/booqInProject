package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;

import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.repository.user.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserValidationService userValidationService;



    @Transactional
    public void registerUser(User user) {
        user.setPassword(passwordEncoder.encode("LePetitSelEnPlus" + user.getPassword()));
        user.setAuthority(new Authority(Authority.AuthorityLevel.USER));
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

        var userToValid = userRepository.findById(validation.getUser().getUsername()).orElse(null);
        if (userToValid == null ) {
            return false;
        }
        //System.out.println(userToValid.getUsername());
        userToValid.setActive(true);
        userRepository.save(userToValid);
        return true;
    }

    /***
     * @param search Search
     * @return Corresponding collection of User based on the search criteria and content
     */
    public Iterable<User> search(Search search) {
        return switch (search.criteria()) {
            case ALL -> userRepository.findAll();
            case USERS ->  List.of();
            case CATEGORIES -> List.of();
            case COLLECTIONS -> List.of();
            case BOOKS -> List.of();
            case AUTHORS -> List.of();

        };
    }
}
