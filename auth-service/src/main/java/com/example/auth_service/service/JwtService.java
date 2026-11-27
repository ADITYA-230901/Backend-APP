package com.example.auth_service.service;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class JwtService {

    private static final long TOKEN_EXPIRATION_TIME = 100 * 60 * 60;

    private final String secret;

    public JwtService(
            @Value("${jwt.secret}") String secret) {
        this.secret = secret;
    }

    public String generateToken(UserDetails userDetails) {

        String username = userDetails.getUsername();

        log.info("Generating JWT token for user: {}", username);

        String token = Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(
                        new Date(System.currentTimeMillis()
                                + TOKEN_EXPIRATION_TIME)
                )
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();

        log.info("JWT token generated successfully for user: {}", username);

        return token;
    }

    private Key getSignKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {

        Claims claims = extractAllClaims(token);

        return claims.getSubject();
    }

    public Date extractExpiration(String token) {

        Claims claims = extractAllClaims(token);

        return claims.getExpiration();
    }

    public boolean isTokenValid(
            String token,
            UserDetails userDetails) {

        try {

            String username = extractUsername(token);

            if (!username.equals(userDetails.getUsername())) {
                log.warn(
                        "JWT username does not match authenticated user: {}",
                        userDetails.getUsername()
                );

                return false;
            }

            if (isTokenExpired(token)) {

                log.warn(
                        "JWT token expired for user: {}",
                        username
                );

                return false;
            }

            log.info(
                    "JWT token validation successful for user: {}",
                    username
            );

            return true;

        } catch (Exception e) {

            log.warn(
                    "JWT token validation failed: {}",
                    e.getMessage()
            );

            return false;
        }
    }

    public boolean isTokenExpired(String token) {

        return extractExpiration(token)
                .before(new Date());
    }

    private Claims extractAllClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
