package fr.uge.booqin.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;

/// A custom authentication entry point that redirects unauthorized users to the login page.
@Component
@Slf4j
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
        var uri = request.getRequestURI();
        log.warn("Unauthorized access to : {} {}", request.getMethod(), uri);
        if (uri.startsWith("/api/v1/")) {
            log.info("Unauthorized heavy client");
            // https://stackoverflow.com/a/19788700
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getOutputStream().println("{ \"message\": \"" + authException.getMessage() + "\" }");
            return;
        }
        // Sinon (client léger), on redirige vers /login si non authentifié
        response.sendRedirect("/login");
    }
}
