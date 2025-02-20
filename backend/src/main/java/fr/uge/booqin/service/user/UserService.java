package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@AllArgsConstructor
@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserValidationService userValidationService;



    @Transactional
    public void registerUser(User user) {
        Objects.requireNonNull(user);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        user = userRepository.save(user);
        userValidationService.registerValidation(user);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Utilisateur authentifié : " + authentication.getPrincipal());
        System.out.println("a \n a \n a \n a");
    }

    public void checkAuthenticationStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            System.out.println("Utilisateur connecté : " + authentication.getName());
        } else {
            System.out.println("Aucun utilisateur authentifié.");
        }
    }

    public boolean authenticate(String username, String password) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(password);
        var userz = findByUsername(username).orElse(new User());
        System.out.println("Utilisateur trouvé : " + userz.getUsername());
        return findByUsername(username)
                .map(user -> passwordEncoder.matches( password, user.getPassword()))
                .orElse(false);
    }

    public Optional<User> findByUsername(String username) {
        Objects.requireNonNull(username);
        var users = userRepository.findByUsernameContainingIgnoreCase(username);

        return users.isEmpty() ? Optional.empty() : Optional.of(userRepository.findByUsernameContainingIgnoreCase(username).get(0));
    }

    public Optional<User> findByMail(String email) {
        Objects.requireNonNull(email);
        return userRepository.findByEmail(email);
    }

    @Transactional
    public boolean userValidations(String validationCode) {
        Objects.requireNonNull(validationCode);

        var validation = userValidationService.findByCode(validationCode).orElse(null);
        if (validation == null || Instant.now().isAfter(validation.getExpired())) {
            return false;
        }

        var userToValid = findByUsername(validation.getUser().getUsername()).orElse(null);
        if (userToValid == null ) {
            return false;
        }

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

    @Transactional
    public void addCollectionToUser(String username, BookCollection collection){
        Objects.requireNonNull(username);
        Objects.requireNonNull(collection);
        var user = userRepository.findByIdFetchCollections(username)
                .orElseThrow(() -> new IllegalArgumentException("No user with username : " + username));

        user.getCollections().add(collection);
        collection.setUser(user);
        userRepository.save(user);
    }
}
