package fr.uge.booqin.security;

import fr.uge.booqin.repository.user.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@AllArgsConstructor
@EnableWebSecurity
public class ApplicationSecurityConfig {

    private final JwtFilter jwtFilter;
    private final ProtectedEntryPointRedirection protectedRedirection;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                        .csrf(AbstractHttpConfigurer::disable)
                        .authorizeHttpRequests(
                                authorize -> {
                                    authorize.requestMatchers("/admin/**").hasRole("ADMIN");
                                    authorize.requestMatchers("/register-book-*","/profile","/already-logged", "/my-collections").authenticated();
                                    authorize.anyRequest().permitAll();
                                }
                        )
                        .sessionManagement(session ->
                                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                        )
                        .logout(logout -> logout
                                .logoutUrl("/logout")
                                .invalidateHttpSession(true)  // Invalide la session
                                .clearAuthentication(true)    // Efface l'authentification
                                .deleteCookies("JSESSIONID", "remember-me", "JWT")  // Supprime le cookie de session et le cookie "remember-me"
                        ).exceptionHandling(exception -> exception
                                // 403 FORBIDDEN -> .accessDeniedHandler()
                                .authenticationEntryPoint(protectedRedirection)
                        )
                        .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class)
                        .build();
    }
}
