package fr.uge.booqin.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;


@Service
public class UnknownPathRedirectFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();

        // Ici, vous définissez votre logique pour déterminer si l'URL est "inconnue".
        // Par exemple, on peut autoriser certaines URLs et rediriger les autres.
        if (shouldRedirect(path)) {
            response.sendRedirect(request.getContextPath() + "/home");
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
            path.contains(".")) { // évite par exemple les fichiers statiques
            return false;
        }
        return true;
    }
}
