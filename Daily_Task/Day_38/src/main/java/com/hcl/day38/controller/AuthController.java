package com.hcl.day38.controller;

import com.hcl.day38.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    public record LoginRequest(String username, String password) {}
    public record RefreshRequest(String refreshToken) {}

    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authManager, JwtService jwtService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/auth/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        String role = auth.getAuthorities().iterator().next().getAuthority();
        return Map.of(
                "accessToken", jwtService.generateAccessToken(auth.getName(), role),
                "refreshToken", jwtService.generateRefreshToken(auth.getName(), role),
                "expiresInSeconds", 300
        );
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<Map<String, Object>> refresh(@RequestBody RefreshRequest request) {
        try {
            Claims claims = jwtService.parseAndValidate(request.refreshToken());
            if (!"refresh".equals(claims.get("type", String.class))) {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid token type"));
            }
            String newAccess = jwtService.generateAccessToken(
                    claims.getSubject(), claims.get("role", String.class));
            return ResponseEntity.ok(Map.of("accessToken", newAccess, "expiresInSeconds", 300));
        } catch (Exception ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Refresh token invalid or revoked"));
        }
    }

    @PostMapping("/auth/logout")
    public Map<String, String> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) RefreshRequest body) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwtService.revoke(authHeader.substring(7));
        }
        if (body != null && body.refreshToken() != null) {
            jwtService.revoke(body.refreshToken());
        }
        return Map.of("message", "Logged out; tokens revoked");
    }

    @GetMapping("/protected/me")
    public Map<String, Object> me(Authentication auth) {
        return Map.of("user", auth.getName(), "authorities", auth.getAuthorities());
    }
}
