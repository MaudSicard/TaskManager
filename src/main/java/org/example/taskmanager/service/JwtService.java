package org.example.taskmanager.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.taskmanager.domain.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * SERVICE RESPONSIBLE FOR JWT MANAGEMENT
 * --------------------------------------
 * This class centralizes all logic related to JSON Web Tokens (JWT):
 * 1. TOKEN GENERATION
 *    - Creates signed JWTs containing user information (username, role).
 *    - Supports both access tokens and refresh tokens.
 * 2. TOKEN VALIDATION
 *    - Verifies that the token is correctly signed using the secret key.
 *    - Ensures the token is not expired.
 *    - Ensures the token belongs to the expected user.
 * 3. TOKEN PARSING
 *    - Extracts claims (payload) from the token.
 *    - Provides helper methods to extract specific fields (e.g., username).
 * This service is stateless: it does not store tokens.
 * All validation is done by verifying the token itself.
 */
@Service
public class JwtService {

    // 🔐 Cryptographic key used to sign and verify JWTs (HS256 algorithm)
    private final SecretKey signingKey;

    // ⏳ Default token validity duration in milliseconds (used by generateToken)
    private final long expiration;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration
    ) {
        // The secret is expected to be Base64-encoded in application.properties
        byte[] decodedKey = io.jsonwebtoken.io.Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(decodedKey);

        this.expiration = expiration;
    }

    /**
     * Generates a JWT using the configured default expiration.
     * Kept mainly for backward compatibility or simple use cases.
     */
    public String generateToken(User user) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(user.getUsername())
                .claim("role", user.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expiration)))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Generates a short-lived access token (e.g., 15 minutes).
     * This token is used to access protected resources.
     */
    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(15 * 60); // 15 minutes

        return Jwts.builder()
                .subject(user.getUsername())
                .claim("role", user.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Generates a long-lived refresh token (e.g., 7 days).
     * This token is used only to obtain new access tokens.
     */
    public String generateRefreshToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(7 * 24 * 60 * 60); // 7 days

        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Extracts the username (subject) from the token.
     */
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    /**
     * Validates the token for a given user.
     * A token is valid if:
     * - The username inside matches the expected user
     * - The token is not expired
     */
    public boolean isTokenValid(String token,  UserDetails userDetails) {
        return userDetails.getUsername().equals(extractUsername(token))
                && !isTokenExpired(token);
    }

    /**
     * Checks whether the token is expired.
     */
    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    /**
     * Parses and validates the token using the new JJWT 0.12.x API.
     * Verifies the signature and returns the claims.
     */
    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
