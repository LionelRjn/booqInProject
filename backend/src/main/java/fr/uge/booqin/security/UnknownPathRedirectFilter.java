package fr.uge.booqin.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;


@Service
public class UnknownPathRedirectFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();

        if (shouldRedirect(path)) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAuthenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken); // spring peut générer un jwt pour les sessions anonyme

        if (shouldBeLogged(path) &&  !isAuthenticated) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        filterChain.doFilter(request, response);
    }
    
    private boolean shouldRedirect(String path) {
        if (path.startsWith("/login") || 
            path.startsWith("/register") || 
            path.startsWith("/validation") ||
            path.startsWith("/profile") ||
            path.startsWith("/home") ||
            path.startsWith("/already-logged") ||
            path.startsWith("/search") || path.startsWith("/v1") ||
            path.contains(".")) { // évite par exemple les fichiers statiques
            return false;
        }
        return true;
    }

    // deja implémenté via ".formLogin" mais celui-ci entre en conflit avec la redirection vers la home et notre definition du login
    private boolean shouldBeLogged(String path) {
        if (path.equals("/login") ||
                path.equals("/register") ||
                path.equals("/validation") || path.startsWith("/v1") ||
                path.equals("/home")) {
            return false;
        }
        return true;
    }
}
