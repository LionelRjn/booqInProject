package fr.uge.booqin.security;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.user.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;


@Service
public class JwtService {
    private final String encryptionKey;
    private final UserService userService;

    public JwtService(@Value("${JWT_SECRET}") String encryptionKey, UserService userService) {
        this.encryptionKey = Objects.requireNonNull(encryptionKey);
        this.userService = Objects.requireNonNull(userService);
    }

    public String generateJwt(String username) {
        Objects.requireNonNull(username);
        var user = userService.findByUsername(username).orElse(null);
        if (user == null || !user.isActive() ) {
            return null;
        }
        return jwtGeneration(user);
    }

    public String jwtGeneration(User user) {
        Objects.requireNonNull(user);
        var currentTime = System.currentTimeMillis();
        var expirationTime = currentTime + 24 * 60 * 60 * 1000; // 24h
        var claims = Map.of(
                "username", user.getUsername()
                ,"email", user.getEmail()
                , Claims.SUBJECT , user.getUsername()
                , Claims.EXPIRATION , new Date(expirationTime)
                );


        return Jwts.builder()
                .issuedAt(new Date(currentTime))
                .expiration(new Date(expirationTime))
                .subject(user.getUsername())
                .claims(claims)
                .signWith(getKey())
                .compact();
    }

    private SecretKey getKey() {
        var decoder = Decoders.BASE64.decode(encryptionKey);
        return Keys.hmacShaKeyFor(decoder);
    }

    public String findUserNameByJwt(String jwt) {
        Objects.requireNonNull(jwt);
        return getClaim(jwt,Claims::getSubject);
    }



    private <T> T getClaim(String jwt, Function<Claims,T> function) {
        Objects.requireNonNull(jwt);
        Objects.requireNonNull(function);

        var claims = getAllClaims(jwt);
        if (claims == null) {
            System.err.println("Les claims du JWT sont nulles !");
            return null; // Éviter le NullPointerException
        }

        return function.apply(claims);
    }


    public Claims getAllClaims(String jwt) {
        Objects.requireNonNull(jwt);
        try {
            return Jwts.parser() // ✅ Nouvelle façon de parser un JWT
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(jwt)
                    .getPayload();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isTokenExpired(String jwt) {
        Objects.requireNonNull(jwt);
        Date expirationDate = getClaim(jwt, Claims::getExpiration);
        if (expirationDate == null) {
            System.err.println("Impossible de récupérer la date d'expiration du JWT !");
            return true; // Considérer le token comme expiré
        }
        return expirationDate.before(new Date());
    }

}
