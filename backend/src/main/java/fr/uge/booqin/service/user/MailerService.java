package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.PasswordResetToken;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.repository.user.PasswordResetTokenRepository;
import fr.uge.booqin.repository.user.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Objects;

@AllArgsConstructor
@Service
public class MailerService {
    private final JavaMailSender javaMailSender;
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    /**
     * Sends a confirmation code via email to the user.
     *
     * @param userValidation The user validation object containing the email and confirmation code.
     * @throws NullPointerException if userValidation is null.
     */
    public void sendConfirmationCode(UserValidation userValidation) {
        Objects.requireNonNull(userValidation);
        var mail = new SimpleMailMessage();
        mail.setFrom("projectbooqin@gmail.com");
        mail.setTo(userValidation.getUser().getEmail());
        mail.setSubject("Account confirmation code");
        mail.setText("Here is your activation code: " + userValidation.getCode());
        javaMailSender.send(mail);
    }

    public void sendResetPasswordEmail(String email) {
        Objects.requireNonNull(email);
        var user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Email not found"));

        // Création du token
        PasswordResetToken resetToken = new PasswordResetToken(user); // expire en 30 min
        passwordResetTokenRepository.save(resetToken);


        // Envoi du mail
        var mail = new SimpleMailMessage();
        mail.setFrom("projectbooqin@gmail.com");
        mail.setTo(user.getEmail());
        mail.setSubject("Password Reset");
        mail.setText("Click the following link to reset your password: \n"
                + "http://localhost:8080/password-reset/confirm?token=" + resetToken.getToken());
        javaMailSender.send(mail);
    }
}
