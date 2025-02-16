package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.repository.user.UserValidationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

@AllArgsConstructor
@Service
public class UserValidationService {

    private UserValidationRepository userValidationRepository;

    private MailerService mailerService;

    @Transactional
     public void registerValidation(User user) {
        Objects.requireNonNull(user);
        var validation = new UserValidation(user);
        userValidationRepository.save(validation);
        mailerService.sendConfirmationCode(validation);
    }

    @Transactional
    public void registerValidationTime(String validationCode) {
        Objects.requireNonNull(validationCode);
        var validation = userValidationRepository.findByCode(validationCode).orElseThrow(NoSuchElementException::new); // créer une exception
        validation.setActivated(Instant.now());
        userValidationRepository.save(validation);
    }

    public Optional<UserValidation> findByCode(String validationCode) {
        Objects.requireNonNull(validationCode);
        return userValidationRepository.findByCode(validationCode);
    }
}
