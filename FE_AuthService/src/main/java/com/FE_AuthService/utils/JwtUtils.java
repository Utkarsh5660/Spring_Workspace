package com.FE_AuthService.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.function.Function;

@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String extractUsername(String token) {
        try {
            String username = extractClaim(token, Claims::getSubject);
            logger.debug("Username extracted from token | username={}", username);
            return username;
        } catch (ExpiredJwtException e) {
            logger.warn("Token is expired | error={}", e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            logger.warn("Token is malformed | error={}", e.getMessage());
            throw e;
        } catch (SignatureException e) {
            logger.warn("Token signature is invalid | error={}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error extracting username | error={}", e.getMessage(), e);
            throw e;
        }
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            logger.warn("JWT is expired | error={}", e.getMessage());
            throw e;
        } catch (UnsupportedJwtException e) {
            logger.warn("JWT is unsupported | error={}", e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            logger.warn("JWT is malformed | error={}", e.getMessage());
            throw e;
        } catch (SignatureException e) {
            logger.warn("JWT signature validation failed | error={}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error parsing JWT | error={}", e.getMessage(), e);
            throw e;
        }
    }

    public Date extractExpiration(String token) {
        Date exp = extractClaim(token, Claims::getExpiration);
        logger.debug("Token expiration extracted | expiration={}", exp);
        return exp;
    }

    public Boolean isTokenExpired(String token) {
        boolean expired = extractExpiration(token).before(new Date());
        if (expired) {
            logger.warn("Token is expired | expiredAt={}", extractExpiration(token));
        } else {
            logger.debug("Token is not expired | expiration={}", extractExpiration(token));
        }
        return expired;
    }

    public String generateToken(String username, List<String> roles) {
        long start = System.currentTimeMillis();
        try {
            logger.info("Generating token | username={}", username);
            Map<String, Object> claims = new HashMap<>();
            claims.put("roles", roles);                      // ✅ roles now included
            String token = createToken(claims, username);
            logger.info("Token generated successfully | username={} duration={}ms",
                    username, System.currentTimeMillis() - start);
            return token;
        } catch (Exception e) {
            logger.error("Token generation failed | username={} error={} duration={}ms",
                    username, e.getMessage(), System.currentTimeMillis() - start, e);
            throw e;
        }
    }

    private String createToken(Map<String, Object> claims, String subject) {
        try {
            logger.debug("Creating token | subject={} expiresIn={}ms", subject, expiration);
            return Jwts.builder()
                    .setClaims(claims)
                    .setSubject(subject)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + expiration))
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
        } catch (Exception e) {
            logger.error("Token creation failed | subject={} error={}", subject, e.getMessage(), e);
            throw e;
        }
    }

    public Boolean validateToken(String token, String username) {
        long start = System.currentTimeMillis();
        try {
            logger.info("Validating token | username={}", username);
            final String extractedUsername = extractUsername(token);
            boolean isValid = username.equals(extractedUsername) && !isTokenExpired(token);
            if (isValid) {
                logger.info("Token is valid | username={} duration={}ms",
                        username, System.currentTimeMillis() - start);
            } else {
                logger.warn("Token is invalid | username={} extractedUsername={} duration={}ms",
                        username, extractedUsername, System.currentTimeMillis() - start);
            }
            return isValid;
        } catch (Exception e) {
            logger.error("Token validation failed | username={} error={} duration={}ms",
                    username, e.getMessage(), System.currentTimeMillis() - start, e);
            return false;
        }
    }
}