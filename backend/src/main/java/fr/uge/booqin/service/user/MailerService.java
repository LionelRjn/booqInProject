package fr.uge.booqin.service.user;

import fr.uge.booqin.hibernate.entity.user.UserValidation;
import lombok.AllArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class MailerService {
    private final JavaMailSender javaMailSender;

    public void sendConfirmationCode(UserValidation userValidation) {
        var mail = new SimpleMailMessage();
        mail.setFrom("projectbooqin@gmail.com");
        mail.setTo(userValidation.getUser().getEmail());
        mail.setSubject("Account confirmation code");
        mail.setText("Voici votre code d'activation :" + userValidation.getCode());
        javaMailSender.send(mail);

    }
}
