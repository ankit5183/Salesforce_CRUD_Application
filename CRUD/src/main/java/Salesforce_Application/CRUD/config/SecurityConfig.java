package Salesforce_Application.CRUD.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        // CSRF Repository
        CookieCsrfTokenRepository csrfRepository =
                CookieCsrfTokenRepository.withHttpOnlyFalse();

        // Configure CSRF Cookie
        csrfRepository.setCookieCustomizer(cookie -> cookie
                .sameSite("None")
                .secure(true)
                .path("/")
        );

        http
            // CORS Configuration
            .cors(cors -> cors
                .configurationSource(corsConfigurationSource())
            )

            // CSRF Configuration
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfRepository)
                .csrfTokenRequestHandler(
                    new CsrfTokenRequestAttributeHandler()
                )
            )

            // Authorization Configuration
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/error",
                    "/login",
                    "/auth/success",
                    "/api/csrf",
                    "/favicon.ico",
                    "/oauth2/**"
                ).permitAll()

                .requestMatchers(
                    "/api/salesforce/**"
                ).authenticated()

                .anyRequest().authenticated()
            )

            // OAuth2 Login
            .oauth2Login(oauth -> oauth
                .defaultSuccessUrl("/auth/success", true)
            );

        return http.build();
    }

    // CORS Configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
            List.of(
                "https://salesforce-crud-application-site.onrender.com"
            )
        );

        config.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "OPTIONS"
            )
        );

        config.setAllowedHeaders(
            List.of(
                "Content-Type",
                "X-XSRF-TOKEN",
                "X-CSRF-TOKEN"
            )
        );

        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
