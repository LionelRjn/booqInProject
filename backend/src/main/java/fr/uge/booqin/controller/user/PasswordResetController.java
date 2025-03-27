package fr.uge.booqin.controller.user;

import fr.uge.booqin.service.user.MailerService;
import fr.uge.booqin.service.user.PasswordResetTokenService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller for managing password reset requests (requesting a reset, confirming, and resetting the password).
 */
@AllArgsConstructor
@Controller
public class PasswordResetController {
    private final PasswordResetTokenService passwordResetTokenService;
    private final MailerService mailerService;

    /**
     * Displays the page for requesting a password reset.
     *
     * @return The name of the view for the password reset request page
     */
    @GetMapping("/password-reset")
    public String showResetRequestPage() {
        return "user/passwordReset";
    }

    /**
     * Handles the password reset request. Sends a reset email to the provided email address.
     *
     * @param email The email address to send the password reset link
     * @param model The model used to pass attributes to the view
     * @return The name of the view for the password reset request page with a success message
     */
    @PostMapping("/password-reset")
    public String requestReset(@RequestParam String email, Model model) {
        mailerService.sendResetPasswordEmail(email);
        model.addAttribute("message", "Un email de réinitialisation a été envoyé.");
        return "user/passwordReset";
    }

    /**
     * Displays the page to enter a new password using the token from the reset email.
     *
     * @param token The reset token from the email
     * @param model The model used to pass attributes to the view
     * @return The name of the view for the password reset confirmation page
     */
    @GetMapping("/password-reset/confirm")
    public String showResetForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "user/passwordResetConfirm";
    }

    /**
     * Handles the password reset process by updating the password.
     *
     * @param token       The reset token from the URL
     * @param newPassword The new password to set for the user
     * @param model       The model used to pass attributes to the view
     * @return A redirection to the login page if successful or the password reset confirmation page with an error message if the token is invalid or expired
     */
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
