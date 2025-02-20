package fr.uge.booqin.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;

/// A custom authentication entry point that redirects unauthorized users to the login page.
@Component
public class ProtectedEntryPointRedirection implements AuthenticationEntryPoint {

    /// Handles unauthorized access by redirecting to the login page.
    ///
    /// ## Behavior
    /// - Redirects the user to `/login`.
    ///
    /// @param request The HTTP request that triggered authentication failure.
    /// @param response The HTTP response to send back.
    /// @param authException The HTTP response to modify for redirection.
    /// @throws IOException If an input or output error occurs during redirection.
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) 
            throws IOException {
        System.err.println("Accès non autorisé à : " + request.getRequestURI() + " -> Redirection vers /login");
        response.sendRedirect("/login"); // Redirige vers la page de connexion si non authentifié
    }
}
