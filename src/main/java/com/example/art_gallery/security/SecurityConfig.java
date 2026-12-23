package com.example.art_gallery.security;

import com.example.art_gallery.repository.UserRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

// The access rules of the whole backend: who may do what, and which websites may
// talk to it. In short, anyone can look and send a message; only the admin can
// change anything or read messages.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final UserRepository userRepository;

    public SecurityConfig(JwtFilter jwtFilter, UserRepository userRepository) {
        this.jwtFilter = jwtFilter;
        this.userRepository = userRepository;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // This protection is for logins kept in cookies. Ours is a token
                // sent on purpose with each request, so it is not needed.
                .csrf(csrf -> csrf.disable())
                // The server remembers nobody between requests; the token says it all
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // The rules are read from top to bottom, and the first match wins
                .authorizeHttpRequests(auth -> auth
                        // Browsers ask "may I?" before some requests
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // The API's own documentation pages
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        // Logging in
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        // Anyone can send a message, only the admin can read them
                        .requestMatchers(HttpMethod.POST, "/api/v1/contact").permitAll()
                        .requestMatchers("/api/v1/contact/**").hasRole("ADMIN")
                        // Anyone can look at artworks, only the admin can change them
                        .requestMatchers(HttpMethod.GET, "/api/v1/artworks/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/artworks/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/artworks/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/artworks/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/images/**").hasRole("ADMIN")
                        // Anyone can read the About page, only the admin can change it
                        .requestMatchers(HttpMethod.GET, "/api/v1/about").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/v1/about").hasRole("ADMIN")
                        // Everything not listed above needs a login
                        .anyRequest().authenticated()
                )
                // Read the token first, so the rules above know who is asking
                .addFilterBefore(jwtFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Passwords are stored scrambled with BCrypt. They can be checked but not turned
    // back into the original, even by someone who steals the database.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Browsers only let a website use this API if the API allows that site (this
    // is called CORS). These are the addresses of our own site.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // A developer's own computer
        config.setAllowedOrigins(List.of("http://localhost:5173", "http://127.0.0.1:5173"));
        // The live site: its old address, its new ones, and Vercel's test versions
        config.addAllowedOriginPattern("https://solomia-art-gallery.vercel.app");
        config.addAllowedOriginPattern("https://solomiia-art.me");
        config.addAllowedOriginPattern("https://www.solomiia-art.me");
        config.addAllowedOriginPattern("https://*.vercel.app");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);

        // Use these settings for every address of the API
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
