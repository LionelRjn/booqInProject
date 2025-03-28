package fr.uge.booqin.controller.user;

import fr.uge.booqin.service.user.MailerService;
import fr.uge.booqin.service.user.PasswordResetTokenService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/// Controller handling the complete password reset workflow.
///
/// Manages the following steps:
/// 1. Reset request initiation
/// 2. Email sending with secure token
/// 3. Password update verification
/// 4. Final password change
///
/// Security Note: All reset tokens have limited validity period.
@AllArgsConstructor
@Controller
public class PasswordResetController {
    private final PasswordResetTokenService passwordResetTokenService;
    private final MailerService mailerService;

    /// Displays the password reset request form.
    ///
    /// @return String view path "user/passwordReset"
    @GetMapping("/password-reset")
    public String showResetRequestPage() {
        return "user/passwordReset";
    }

    /// Processes password reset request and sends reset email.
    ///
    /// @param email User's registered email address
    /// @param model View model for status messages
    /// @return String view path "user/passwordReset" with:
    ///         - Success message if email exists
    ///         - No error message if email doesn't exist (security measure)
    @PostMapping("/password-reset")
    public String requestReset(@RequestParam String email, Model model) {
        mailerService.sendResetPasswordEmail(email);
        model.addAttribute("message", "Un email de réinitialisation a été envoyé.");
        return "user/passwordReset";
    }

    /// Displays password reset form for valid tokens.
    ///
    /// @param token Secure reset token from email link
    /// @param model View model containing the token
    /// @return String view path "user/passwordResetConfirm"
    @GetMapping("/password-reset/confirm")
    public String showResetForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "user/passwordResetConfirm";
    }

    /// Processes the password change request.
    ///
    /// @param token Secure reset token for verification
    /// @param newPassword New password to set
    /// @param model View model for error messages
    /// @return String path:
    ///         - Redirect to "/login" on success
    ///         - "user/passwordResetConfirm" with error on invalid token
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
