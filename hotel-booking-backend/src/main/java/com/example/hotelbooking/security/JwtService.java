package com.example.hotelbooking.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.WeakKeyException;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final long expirationMillis;
    private final SecretKey signingKey;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expirationMillis}") long expirationMillis) {
        this.expirationMillis = expirationMillis;
        this.signingKey = buildSigningKey(secret);
    }

    public String generateToken(UserDetails userDetails, String role) {
        return generateToken(userDetails, role, null);
    }

    public String generateToken(UserDetails userDetails, String role, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("userId", userId);
        return generateToken(claims, userDetails.getUsername());
    }

    public String generateToken(String subject, String role) {
        return generateToken(subject, role, null);
    }

    public String generateToken(String subject, String role, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("userId", userId);
        return generateToken(claims, subject);
    }

    public Long getUserIdFromToken(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    public boolean isTokenValid(String token) {
        return !isTokenExpired(token);
    }

    private String generateToken(Map<String, Object> extraClaims, String subject) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMillis);

        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private static SecretKey buildSigningKey(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "Missing jwt.secret. Set JWT_SECRET to a Base64-encoded key of at least 256 bits (32 bytes).");
        }

        try {
            return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        } catch (IllegalArgumentException base64DecodeFailed) {
            try {
                return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            } catch (WeakKeyException weakKey) {
                throw new IllegalStateException(
                        "jwt.secret is too short for HS256 (must be >= 256 bits / 32 bytes). "
                                + "Provide a longer value or a Base64-encoded 32+ byte key via JWT_SECRET.",
                        weakKey);
            }
        } catch (WeakKeyException weakKey) {
            throw new IllegalStateException(
                    "jwt.secret decodes to < 256 bits / 32 bytes. Provide a Base64-encoded 32+ byte key via JWT_SECRET.",
                    weakKey);
        }
    }
}
