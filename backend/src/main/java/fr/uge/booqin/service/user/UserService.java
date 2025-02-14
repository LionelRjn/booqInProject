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
    public List<User> search(Search search) {
        return switch (search.criteria()) {
            case ALL, USERS -> userRepository.findByUsernameContainingIgnoreCase(search.content());
            case CATEGORIES, COLLECTIONS, BOOKS, AUTHORS -> List.of();
        };
    }

    public void populateMockData() {
        int i = 0;
        var u1 = userRepository.save(withUsername("yann", i++));
        var u2 = userRepository.save(withUsername("Yann", i++));
        var u3 = userRepository.save(withUsername("YannLecteur", i++));
        var u4 = userRepository.save(withUsername("Lecteuryann2", i++));
        var u5 = userRepository.save(withUsername("Lionel", i++));
        var u6 = userRepository.save(withUsername("Sami", i++));
    }

    private User withUsername(String username, int i) {
        User user = new User();
        user.setUsername(username);
        user.setEmail("temp.mail" + i + "@gmail.com");
        user.setFirstname("Loremp ipsum");
        user.setLastname("Loremp ipsum");
        user.setPassword("Loremp ipsum");
        return user;
    }
}
