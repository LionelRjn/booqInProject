package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.UserValidation;
import lombok.AllArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Objects;

@AllArgsConstructor
@Service
public class MailerService {
    private final JavaMailSender javaMailSender;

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
}
