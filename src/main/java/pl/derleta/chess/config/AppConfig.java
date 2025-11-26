package pl.derleta.chess.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.MissingCsrfTokenException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuration class for defining application-level configurations and beans.
 * This class enables web security configuration and provides bean definitions
 * for RestTemplate, SecurityFilterChain, and CORS configuration source.
 * <p>
 * It is annotated with `@Configuration` and `@EnableWebSecurity` to mark it as a
 * Spring configuration class and enable security features.
 */
@Configuration
@EnableWebSecurity
public class AppConfig {

    /**
     * Specifies the list of allowed origins for Cross-Origin Resource Sharing (CORS).
     * This variable is populated with values from the application configuration
     * property `cors.allowed-origins`. It is used to define which domains are permitted
     * to make cross-origin requests to the server.
     * <p>
     * Each origin in the array represents a specific domain or wildcard explicitly
     * allowed to communicate with the application, as part of CORS configuration.
     */
    @Value("${cors.allowed-origins}")
    private String[] allowedOrigins;

    /**
     * Provides a singleton instance of {@code RestTemplate} as a bean in the Spring application context.
     * The {@code RestTemplate} is a synchronous client to perform HTTP requests for communication
     * with external APIs or services.
     *
     * @return a {@code RestTemplate} instance
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * Configures the {@code SecurityFilterChain} bean for the application, setting up security rules such as CORS,
     * CSRF handling, request authorization, and exception handling.
     * <p>
     * The method disables CSRF for demonstration purposes and configures CORS using a {@code CorsConfigurationSource}.
     * By default, all incoming requests are permitted without authentication.
     *
     * @param http the {@code HttpSecurity} object used to configure security settings for the application
     * @return a configured {@code SecurityFilterChain} instance
     * @throws Exception if an error occurs during the security configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//               FIXME: CSRF should be enabled
//                .csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll())
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling.accessDeniedHandler((_, response, exception) -> {
                            if (exception instanceof MissingCsrfTokenException) {
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                response.getWriter().write("CSRF token is missing or invalid.");
                            } else {
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                String message = String.format("Access Denied: %s", exception.getMessage());
                                response.getWriter().write(message);
                            }
                        }));
        return http.build();
    }

    /**
     * Configures and provides a CORS (Cross-Origin Resource Sharing) configuration source.
     * This method defines allowed origins, HTTP methods, headers, and additional settings
     * to control how resources are shared across different domains in the application.
     *
     * @return an instance of {@code CorsConfigurationSource} configured with the specified CORS rules
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOrigins(
                Arrays.stream(allowedOrigins).toList()
        );
        corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        corsConfiguration.setAllowedHeaders(List.of("*"));
        corsConfiguration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);
        return source;
    }

}
