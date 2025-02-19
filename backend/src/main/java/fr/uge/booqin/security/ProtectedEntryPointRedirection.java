package fr.uge.booqin.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class ProtectedEntryPointRedirection implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) 
            throws IOException, ServletException {
        System.out.println("Accès non autorisé à : " + request.getRequestURI() + " -> Redirection vers /login");
        response.sendRedirect("/login"); // Redirige vers la page de connexion si non authentifié
    }
}
