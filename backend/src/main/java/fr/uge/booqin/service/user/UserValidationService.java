package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.repository.user.UserValidationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

@AllArgsConstructor
@Service
public class UserValidationService {

    private UserValidationRepository userValidationRepository;
    private MailerService mailerService;

    /**
     * Registers a validation entry for a user and sends a confirmation email.
     *
     * @param user The user to validate.
     * @throws NullPointerException if the user is null.
     */
    @Transactional
    public void registerValidation(User user) {
        Objects.requireNonNull(user);
        var validation = new UserValidation(user);
        userValidationRepository.save(validation);
        mailerService.sendConfirmationCode(validation);
    }

    /**
     * Registers the activation time of a validation code.
     *
     * @param validationCode The validation code.
     * @throws NullPointerException if the validation code is null.
     * @throws NoSuchElementException if the validation code is not found.
     */
    @Transactional
    public void registerValidationTime(String validationCode) {
        Objects.requireNonNull(validationCode);
        var validation = userValidationRepository.findByCode(validationCode)
                .orElseThrow(NoSuchElementException::new);
        validation.setActivated(Instant.now());
        userValidationRepository.save(validation);
    }

    /**
     * Finds a user validation entry by validation code.
     *
     * @param validationCode The validation code.
     * @return An {@code Optional<UserValidation>} containing the validation entry if found, otherwise empty.
     * @throws NullPointerException if the validation code is null.
     */
    public Optional<UserValidation> findByCode(String validationCode) {
        Objects.requireNonNull(validationCode);
        return userValidationRepository.findByCode(validationCode);
    }

    /// <summary>
    /// Finds all expired validation entries that haven't been activated.
    /// </summary>
    /// <param name="now">Current timestamp for expiration comparison</param>
    /// <returns>List of expired UserValidation entries</returns>
    public List<UserValidation> findExpiredValidations(Instant now) {
        return userValidationRepository.findByExpiredBeforeAndActivatedIsNull(now);
    }

    /// <summary>
    /// Deletes a validation entry from the system.
    /// </summary>
    /// <param name="validation">The validation entry to delete</param>
    public void deleteValidation(UserValidation validation) {
        userValidationRepository.delete(validation);
    }
}
