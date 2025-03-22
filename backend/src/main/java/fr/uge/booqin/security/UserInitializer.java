package fr.uge.booqin.security;

import fr.uge.booqin.hibernate.entity.user.Address;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.user.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;

@Component
@Slf4j
@Profile("!test")
public class UserInitializer implements CommandLineRunner {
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
                admin -> log.info("Admin already exists"),
                () -> {
                    var adminAuthority = new Authority(Authority.AuthorityLevel.ADMIN);
                    var admin = new User(
                            username,
                            "Admin",
                            "Admin",
                            email,
                            passwordEncoder.encode(password),
                            adminAuthority,
                            new Address(12, "rue Broca", 75005, "Paris", Address.Country.FRANCE)
                    );
                    admin.setActive(true);
                    var likedCollection = new BookCollection("Liked", false, null, new HashSet<>());
                    likedCollection.setOwner(admin);
                    admin.setLikedCollection(likedCollection);
                    userRepository.save(admin);
                    log.info("Admin initialized");
                }
        );
        var existingUser = userRepository.findByUsername("azerty");
        existingUser.ifPresentOrElse(
          user -> log.info("User azerty already present"),
                () -> {
              var user = new User(
                      "azerty",
                      "azerty",
                      "azerty",
                      "azerty@azerty.com",
                      passwordEncoder.encode("azerty"),
                      new Authority(Authority.AuthorityLevel.USER),
                      new Address(14, "rue Mouffetard", 75005, "Paris", Address.Country.FRANCE)
              );
              user.setActive(true);
              var likedCollection = new BookCollection("Liked", false, null, new HashSet<>());
              likedCollection.setOwner(user);
              user.setLikedCollection(likedCollection);
              userRepository.save(user);
              log.info("User azerty initialized");
          }
        );
    }
}
