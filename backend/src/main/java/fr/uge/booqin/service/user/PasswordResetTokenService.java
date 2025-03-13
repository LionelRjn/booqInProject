package fr.uge.booqin.service.user;


import fr.uge.booqin.repository.user.PasswordResetTokenRepository;
import fr.uge.booqin.repository.user.UserRepository;
import lombok.AllArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import fr.uge.booqin.hibernate.entity.user.PasswordResetToken;
import org.springframework.transaction.annotation.Transactional;


import java.util.Objects;

@AllArgsConstructor
@Service
public class PasswordResetTokenService {
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public void resetPassword(String token, String newPassword) {
        Objects.requireNonNull(token);
        Objects.requireNonNull(newPassword);

        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Token"));

        if (resetToken.isExpired()) {
            throw new IllegalStateException("Token is expired");
        }

        var user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);


        passwordResetTokenRepository.delete(resetToken);
    }
}
