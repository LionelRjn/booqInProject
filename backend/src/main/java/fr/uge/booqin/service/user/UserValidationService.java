package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.repository.user.UserValidationRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;

@AllArgsConstructor
@Service
public class UserValidationService {

    private UserValidationRepository userValidationRepository;

    private MailerService mailerService;

    @Transactional
     public void registerValidation(User user) {
        var creation = Instant.now();
        var expiration = creation.plus(20, ChronoUnit.MINUTES);
        var random = new Random();
        var randomInt = random.nextInt(999999);
        var code = String.format("%06d", randomInt);

        var validation = new UserValidation();
        validation.setUser(user);
        validation.setCreation(creation);
        validation.setExpiration(expiration);
        validation.setCode(code);
        userValidationRepository.save(validation);
        mailerService.sendConfirmationCode(validation);
    }

    public UserValidation findByCode(String code) {
         return userValidationRepository.findByCode(code).orElse(null);
    }


}
