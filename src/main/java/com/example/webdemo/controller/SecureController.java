package com.example.webdemo.controller;

import java.time.Instant;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The OAuth 2.0 protected endpoint. SecurityConfig only lets a request reach this method if it
 * carries "Authorization: Bearer <JWT>" with a valid signature, not expired, and scope demo.read.
 */
@RestController
public class SecureController {

    @GetMapping("/api/secure/hello")
    public Map<String, Object> hello(@AuthenticationPrincipal Jwt jwt) {
        // Spring has already validated the token; here we just read claims from it.
        return Map.of(
                "message", "Hello from a protected endpoint!",
                "subject", jwt.getSubject(),               // for client_credentials this is the client id
                "scopes", jwt.getClaimAsStringList("scope"),
                "expiresAt", String.valueOf(jwt.getExpiresAt()),
                "serverTime", Instant.now().toString());
    }
}
