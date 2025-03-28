package fr.uge.booqin.security;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Arrays;
import java.util.stream.Stream;

@Configuration
@AllArgsConstructor
@EnableWebSecurity
public class ApplicationSecurityConfig {

    private final JwtFilter jwtFilter;
    private final ProtectedEntryPointRedirection protectedRedirection;

    private static String[] withApiPrefix(String... paths) {
        return Stream.concat(
                Arrays.stream(paths),
                Arrays.stream(paths).map(p -> "/api/v1" + (p.startsWith("/") ? p : "/" + p))
        ).toArray(String[]::new);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                        .csrf(AbstractHttpConfigurer::disable)
                        .authorizeHttpRequests(
                                authorize -> {
                                    authorize.requestMatchers("/admin/**", "/api/v1/admin/**").hasRole("ADMIN");
                                    authorize.requestMatchers(withApiPrefix(
                                            "/register-book-form",
                                            "/register-books-by-author",
                                            "/register-book/**",
                                            "/profile",
                                            "/already-logged",
                                            "/my-collections/**",
                                            "/create-empty-collection",
                                            "/edit-collection/**",
                                            "/delete-collection/**",
                                            "/get-my-collections/**",
                                            "/add-book-to-collection/**",
                                            "/delete-book-from-collection/**",
                                            "/create-new-collection-and-add-a-book-to-it/**",
                                            "/get-my-follow-collections/**",
                                            "/books/lend/**",
                                            "/loans/**",
                                            "/cart",
                                            "/cart/**",
                                            "/payment-status",
                                            "/payment-form",
                                            "/collections/vote-collection/**",
                                            "/smart-collection",
                                            "/borrowing-requests",
                                            "/borrowings",
                                            "/borrowings/**",
                                            "/shipping-label/**",
                                            "/my-subscriptions",
                                            "/notifications",
                                            "/subscribeBook",
                                            "/subscribeCollection",
                                            "/subscribeUser",
                                            "/subscribe",
                                            "/books/notify/toggle/**"
                                    )).authenticated();
                                    authorize.requestMatchers("/api/v1/create-intent/**", "/api/v1/confirm-intent/**",
                                            "api/v1/notifications/**").authenticated();
                                    authorize.anyRequest().permitAll();
                                }
                        )
                        .sessionManagement(session ->
                                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                        )
                        .logout(logout -> logout
                                .logoutUrl("/logout")
                                .invalidateHttpSession(true)
                                .clearAuthentication(true)
                                .deleteCookies("JSESSIONID", "remember-me", "JWT")
                        ).exceptionHandling(exception -> exception
                                // 403 FORBIDDEN -> .accessDeniedHandler()
                                .authenticationEntryPoint(protectedRedirection)
                        )
                        .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class)
                        .build();
    }
}
