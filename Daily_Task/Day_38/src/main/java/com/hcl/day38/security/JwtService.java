package com.hcl.day38.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JwtService {

    // Test-only key (use env var / secrets manager in production)
    private static final String TEST_SECRET = "day38-test-only-jwt-signing-key-at-least-32-bytes-long";
    private static final long ACCESS_TTL_MS = 5 * 60 * 1000;        // 5 minutes
    private static final long REFRESH_TTL_MS = 24 * 60 * 60 * 1000; // 24 hours

    // In-memory revocation list (use Redis in production)
    private final Set<String> revokedTokenIds = ConcurrentHashMap.newKeySet();

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String username, String role) {
        return buildToken(username, role, "access", ACCESS_TTL_MS);
    }

    public String generateRefreshToken(String username, String role) {
        return buildToken(username, role, "refresh", REFRESH_TTL_MS);
    }

    private String buildToken(String username, String role, String type, long ttlMs) {
        Date now = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(username)
                .claim("role", role)
                .claim("type", type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlMs))
                .signWith(signingKey())
                .compact();
    }

    public Claims parseAndValidate(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getId() != null && revokedTokenIds.contains(claims.getId())) {
            throw new IllegalStateException("Token has been revoked");
        }
        return claims;
    }

    public void revoke(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (claims.getId() != null) {
                revokedTokenIds.add(claims.getId());
            }
        } catch (Exception ignored) {
            // Already invalid or expired
        }
    }
}
