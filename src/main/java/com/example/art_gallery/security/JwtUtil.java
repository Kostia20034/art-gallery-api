package com.example.art_gallery.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;

import java.security.Key;
import java.util.Date;

// Creates and checks login tokens (JWTs). A token is like a signed wristband: it
// says who you are and until when it is valid, and nobody can change it without
// breaking the signature. The server needs no list of who is logged in.
@Component
public class JwtUtil {

    // The secret used for signing. It comes from an environment variable, never
    // from the code: anyone who knows it could make their own admin token.
    @Value("${jwt.secret}")
    private String secret;

    private Key SECRET_KEY;

    private final long EXPIRATION = 1000 * 60 * 60 * 24; // 24 hours, in milliseconds

    // Runs once at startup, after the secret has been filled in
    @PostConstruct
    public void init() {
        SECRET_KEY = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Makes a token for someone who has just logged in
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(SECRET_KEY)
                .compact();
    }

    // Whose token is it?
    public String extractEmail(String token) {
        return getClaims(token).getSubject();
    }

    // Reading a token fails if it was changed, was signed by someone else or has
    // expired, so a token that can be read is a valid one
    public boolean isTokenValid(String token) {
        try {
            getClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // What may its owner do?
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // Checks the signature and returns the information inside the token
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
