package fr.uge.booqin.security;

import fr.uge.booqin.service.user.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;

@AllArgsConstructor
@Service
public class JwtFilter extends OncePerRequestFilter {
    private final UserService userService;
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String jwt = null;
        String username = null;

        String path = request.getServletPath();

        var headerAuthorization = request.getHeader("Authorization");
        if (headerAuthorization != null && headerAuthorization.startsWith("Bearer ")) {
            jwt = headerAuthorization.substring(7);
        } else {
            jwt = extractJwtFromCookie(request);  // Vérifier aussi dans les cookies
        }

        if (jwt != null) {
            var expired = jwtService.isTokenExpired(jwt);
            username = jwtService.findUserNameByJwt(jwt);
            if (!expired && username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                var user = userService.findByUsername(username).orElse(null);
                if (user != null) {
                    var authToken = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        }

        if (path.equals("/register") || path.equals("/login") || path.startsWith("/validation")) {
            filterChain.doFilter(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String extractJwtFromCookie(HttpServletRequest request) {
        Objects.requireNonNull(request);
        if (request.getCookies() != null) {
            for (var cookie : request.getCookies()) {
                if ("JWT".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }


}
