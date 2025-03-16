package fr.uge.booqin.security;

import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Profile("!test")
public class UserInitializer implements CommandLineRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserInitializer.class);

    private final BCryptPasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final String username;
    private final String email;
    private final String password;

    public UserInitializer(
            UserRepository userRepository,
            @Value("${admin.username}") String username,
            @Value("${admin.email}") String email,
            @Value("${admin.password}") String password) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.username = Objects.requireNonNull(username);
        this.email = Objects.requireNonNull(email);
        this.password = Objects.requireNonNull(password);
    }

    @Override
    public void run(String[] args) {
        var existingAdmin = userRepository.findByUsername("admin");
        existingAdmin.ifPresentOrElse(
                admin -> LOGGER.info("Admin already exists"),
                () -> {
                    var adminAuthority = new Authority(Authority.AuthorityLevel.ADMIN);
                    var admin = new User(
                            username,
                            "Admin",
                            "Admin",
                            email,
                            passwordEncoder.encode(password),
                            adminAuthority
                    );
                    admin.setActive(true);
                    userRepository.save(admin);
                    LOGGER.info("Admin initialized");
                }
        );
        var existingUser = userRepository.findByUsername("azerty");
        existingUser.ifPresentOrElse(
          user -> LOGGER.info("User azerty already present"),
                () -> {
              var user = new User(
                      "azerty",
                      "azerty",
                      "azerty",
                      "azerty@azerty.com",
                      passwordEncoder.encode("azerty"),
                      new Authority(Authority.AuthorityLevel.USER)
              );
              user.setActive(true);
              userRepository.save(user);
              LOGGER.info("User azerty initialized");
          }
        );
    }
}
