package com.CarSales.config.Security;

import com.CarSales.entity.User;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.MacAlgorithm;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);

    // --- Access Token Properties ---
    @Value("${jwt.secret}")
    private String jwtSecretString;
    @Value("${jwt.expirationMs}")
    private long jwtExpirationMs;
    private SecretKey jwtAccessSecretKey;

    // --- Refresh Token Properties ---
    @Value("${jwt.refresh.secret}")
    private String jwtRefreshSecretString;
    @Value("${jwt.refresh.expirationMs}")
    private long jwtRefreshExpirationMs;
    private SecretKey jwtRefreshSecretKey;

    private final MacAlgorithm signatureAlgorithm = Jwts.SIG.HS512;

    @PostConstruct
    protected void init() {
        this.jwtAccessSecretKey = createKey(jwtSecretString, "Access");
        this.jwtRefreshSecretKey = createKey(jwtRefreshSecretString, "Refresh");
        logger.info("JWT Access Token Expiration: {}ms", jwtExpirationMs);
        logger.info("JWT Refresh Token Expiration: {}ms", jwtRefreshExpirationMs);
    }

    private SecretKey createKey(String secretString, String keyType) {
        try {
            byte[] keyBytes = Decoders.BASE64URL.decode(secretString);
            SecretKey key = Keys.hmacShaKeyFor(keyBytes);
            logger.info("Successfully loaded JWT {} secret key.", keyType);
            return key;
        } catch (Exception e) {
            logger.error("Error creating JWT {} Key: {}. Falling back to insecure generated key. DO NOT USE IN PRODUCTION.", keyType, e.getMessage());
            return signatureAlgorithm.key().build();
        }
    }

    // --- Generate Access Token ---
    public String generateAccessToken(Authentication authentication) {
        User userPrincipal = (User) authentication.getPrincipal();
        List<String> roles = userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + this.jwtExpirationMs);

        return Jwts.builder()
                .subject(userPrincipal.getEmail())
                .claim("roles", roles)
                .claim("userId", userPrincipal.getId())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(jwtAccessSecretKey, signatureAlgorithm)
                .compact();
    }

    // --- Generate Refresh Token ---
    public String generateRefreshToken(Authentication authentication) {
        User userPrincipal = (User) authentication.getPrincipal();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + this.jwtRefreshExpirationMs);

        return Jwts.builder()
                .subject(userPrincipal.getEmail())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(jwtRefreshSecretKey, signatureAlgorithm)
                .compact();
    }

    // --- Get Username from ANY token (useful for refresh) ---
    public String getUsernameFromJWT(String token, SecretKey key) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // --- Validate Access Token ---
    public boolean validateAccessToken(String authToken) {
        return validateToken(authToken, jwtAccessSecretKey, "Access");
    }

    // --- Validate Refresh Token ---
    public boolean validateRefreshToken(String authToken) {
        return validateToken(authToken, jwtRefreshSecretKey, "Refresh");
    }

    // Generic validation logic
    private boolean validateToken(String authToken, SecretKey key, String tokenType) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(authToken);
            return true;
        } catch (JwtException e) {
            logger.error("Invalid JWT {} Token: {}", tokenType, e.getMessage());
        }
        return false;
    }


    public SecretKey getJwtAccessSecretKey() {
        return jwtAccessSecretKey;
    }

    public SecretKey getJwtRefreshSecretKey() {
        return jwtRefreshSecretKey;
    }
}