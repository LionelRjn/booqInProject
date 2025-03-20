package fr.uge.booqin.utils;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.security.Principal;

public class AdminUtils {

    /// Checks if the currently authenticated user has the "ROLE_ADMIN" authority.
    ///
    /// @param principal The currently authenticated user.
    /// @return `true` if the user has the "ROLE_ADMIN" role, `false` otherwise.
    public static boolean isAdmin(Principal principal) {
        if (principal == null) {
            return false;
        }
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
    }
}
