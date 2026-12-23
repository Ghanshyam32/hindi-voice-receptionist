package com.ghanshyam.receptionist.auth;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey key;
    private final Duration validFor;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiry-days}") long expiryDays) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.validFor = Duration.ofDays(expiryDays);
    }

    /** Create the "gate pass" after a successful login. */
    public String createToken(UUID userId, UUID businessId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())                    // who
                .claim("businessId", businessId.toString())    // which shop
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(validFor)))     // valid until
                .signWith(key)                                 // the signature
                .compact();
    }

    /** Check the signature and expiry. Throws an exception if the token is fake or expired. */
    public OwnerPrincipal parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return new OwnerPrincipal(
                UUID.fromString(claims.getSubject()),
                UUID.fromString(claims.get("businessId", String.class)));
    }
}