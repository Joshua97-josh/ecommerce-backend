package com.ecommerce.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JwtUtil — Utility class for all JWT operations.
 *
 * Responsibilities:
 *   1. Generate a signed JWT token from a username
 *   2. Extract claims (subject, expiry, etc.) from a token
 *   3. Validate a token against a UserDetails object
 */
@Component
public class JwtUtil {

    /** Secret key from application.properties (256-bit hex string) */
    @Value("${jwt.secret}")
    private String secretKey;

    /** Token validity in milliseconds (default: 24 hours = 86400000 ms) */
    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // ── Token Generation ──────────────────────────────────────────────────

    /**
     * Generates a JWT token for the given UserDetails.
     *
     * @param userDetails Spring Security user object
     * @return signed JWT string
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates a JWT token with extra claims embedded.
     *
     * @param extraClaims additional payload fields (e.g. role)
     * @param userDetails Spring Security user object
     * @return signed JWT string
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())          // subject = email
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ── Token Validation ─────────────────────────────────────────────────

    /**
     * Validates a token:
     *   - Subject (email) matches the UserDetails
     *   - Token has not expired
     *
     * @param token       JWT string from request header
     * @param userDetails loaded user from DB
     * @return true if valid
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // ── Claim Extraction ─────────────────────────────────────────────────

    /** Extracts the email (subject) from the token */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic claim extractor using a resolver function.
     *
     * @param token          JWT string
     * @param claimsResolver function that maps Claims → T
     * @param <T>            return type
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /** Decodes the hex secret into an HMAC-SHA256 signing key */
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
