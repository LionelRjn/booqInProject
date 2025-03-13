package fr.uge.booqin.controller.user;

import fr.uge.booqin.service.user.MailerService;
import fr.uge.booqin.service.user.PasswordResetTokenService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@AllArgsConstructor
@Controller
public class PasswordResetController {
    private final PasswordResetTokenService passwordResetTokenService;
    private final MailerService mailerService;

    @GetMapping("/password-reset")
    public String showResetRequestPage() {
        return "user/passwordReset";
    }

    @PostMapping("/password-reset")
    public String requestReset(@RequestParam String email, Model model) {
        mailerService.sendResetPasswordEmail(email);
        model.addAttribute("message", "Un email de réinitialisation a été envoyé.");
        return "user/passwordReset";
    }

    @GetMapping("/password-reset/confirm")
    public String showResetForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "user/passwordResetConfirm";
    }

    @PostMapping("/password-reset/confirm")
    public String resetPassword(@RequestParam String token, @RequestParam String newPassword, Model model) {
        try {
            passwordResetTokenService.resetPassword(token, newPassword);
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", "Le lien est invalide ou a expiré.");
            return "user/passwordResetConfirm";
        }
    }
}
