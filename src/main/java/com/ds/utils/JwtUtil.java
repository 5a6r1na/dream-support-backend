package com.ds.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Helper around jjwt 0.12.x. Produces and validates HS256-signed JWTs.
 *
 * The signing secret is read from {@code security.jwt.secret}, which in turn
 * defaults to the JWT_SECRET environment variable in application.yaml. Any
 * value of fewer than 32 bytes is rejected at startup so we can never silently
 * accept a weak key like the literal "secret" that previously shipped in this
 * file.
 */
@Component
public class JwtUtil {

    private final String configuredSecret;
    private final long expirationSeconds;
    private SecretKey signingKey;

    public JwtUtil(
            @Value("${security.jwt.secret}") String configuredSecret,
            @Value("${security.jwt.expiration-seconds:36000}") long expirationSeconds
    ) {
        this.configuredSecret = configuredSecret;
        this.expirationSeconds = expirationSeconds;
    }

    @PostConstruct
    void init() {
        if (configuredSecret == null || configuredSecret.isBlank()) {
            throw new IllegalStateException(
                    "security.jwt.secret is not set. Provide it via the JWT_SECRET env var.");
        }
        // Accept either Base64 (recommended) or raw UTF-8 secrets. We sniff
        // the string for non-Base64 characters first instead of relying on the
        // decoder to throw — jjwt's Decoders.BASE64 raises a RuntimeException
        // subclass (io.jsonwebtoken.io.DecodingException), not the JDK's
        // IllegalArgumentException, so we'd silently miss the fallback path.
        byte[] keyBytes;
        if (looksLikeBase64(configuredSecret)) {
            try {
                keyBytes = Decoders.BASE64.decode(configuredSecret);
            } catch (RuntimeException notBase64) {
                keyBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
            }
        } else {
            keyBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "security.jwt.secret must be at least 256 bits (32 bytes). Generate one with " +
                    "`openssl rand -base64 48` and set JWT_SECRET.");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(UserDetails userDetails, Map<String, Object> extraClaims) {
        Map<String, Object> claims = new HashMap<>(extraClaims == null ? Map.of() : extraClaims);
        Date now = new Date();
        Date exp = new Date(now.getTime() + expirationSeconds * 1000L);
        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(now)
                .expiration(exp)
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(parseAllClaims(token));
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private boolean isExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Cheap heuristic: the string is treated as Base64 only if every character
     * is in the standard or URL-safe Base64 alphabet (plus padding). This lets
     * the dev default secret (which contains '_' and is therefore not standard
     * Base64) fall through to the raw UTF-8 path without surfacing a decoder
     * exception. Note: '_' IS valid in URL-safe Base64, but jjwt's BASE64
     * decoder is the strict variant, so we deliberately reject it here.
     */
    private static boolean looksLikeBase64(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9')
                    || c == '+' || c == '/' || c == '=';
            if (!ok) return false;
        }
        return true;
    }

    private Claims parseAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
