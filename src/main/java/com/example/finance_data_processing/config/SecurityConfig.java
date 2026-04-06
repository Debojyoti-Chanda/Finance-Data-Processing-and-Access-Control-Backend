package com.example.finance_data_processing.config;

import com.example.finance_data_processing.filter.JWTValidationFilter;
import com.example.finance_data_processing.service.SecurityUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final JWTValidationFilter jwtAuthFilter;
    private final SecurityUserDetailsService userDetailsService;

    public SecurityConfig(JWTValidationFilter jwtAuthFilter, SecurityUserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }
    // What is an AuthenticationProvider?
    // It's the component that Spring Security uses to perform authentication.
    // When a user tries to log in, Spring Security will use the configured AuthenticationProvider to verify the user's credentials.
    // In our case, we are using DaoAuthenticationProvider which retrieves user details from our SecurityUserDetailsService and
    // checks the password using the configured PasswordEncoder (BCryptPasswordEncoder in our case).
    @Bean
    public AuthenticationProvider authenticationProvider() {
        // This is the standard provider that uses our UserDetailsService
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Standard API Security: Disable CSRF & enable CORS
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 2. Define Public vs Protected endpoints
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll() // Register & Login are open
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/swagger-ui.html").permitAll()
                        .anyRequest().authenticated()                  // Everything else needs a token
                )

                // 3. Stateless Session Management
                // We don't want sessions/cookies; we want to check the JWT every time
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 4. Set the Provider and the Filter
                .authenticationProvider(authenticationProvider())
                // CRITICAL: Insert our JWT filter before the standard Username/Password filter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    // What is an AuthenticationManager?
    // It's the main component that Spring Security uses to handle authentication requests.
    // When we call authenticationManager.authenticate() (like in our Login controller), Spring Security will delegate to the AuthenticationManager to perform the authentication process.
    // The AuthenticationManager will use the configured AuthenticationProvider (like our DaoAuthenticationProvider) to verify the user's credentials.
    // If authentication is successful, it returns an Authentication object containing the user's details and authorities. If it fails,
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        // Required for the Login controller to verify credentials
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:8080")); // Your React App
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
