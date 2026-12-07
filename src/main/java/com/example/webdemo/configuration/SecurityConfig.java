package com.example.webdemo.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Two security filter chains, checked in @Order:
 *
 * 1. Authorization server (the "token issuer"): handles /oauth2/token, /oauth2/jwks, etc.
 *    The client (demo-client / demo-secret) is registered in application.properties.
 *    In a real system this is Keycloak, Okta, Auth0, Entra ID... and lives outside your app.
 *
 * 2. The app itself, acting as an OAuth 2.0 *resource server*: everything stays public
 *    (Near Miss, batch demo, React UI) except /api/secure/**, which needs a JWT bearer token
 *    with scope "demo.read". The JWT is verified with the authorization server's public key
 *    (Boot wires the JwtDecoder from the same in-memory key pair).
 */
@Configuration
public class SecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfigurer authServer = OAuth2AuthorizationServerConfigurer.authorizationServer();
        http
            .securityMatcher(authServer.getEndpointsMatcher())   // only the /oauth2/** style endpoints
            .with(authServer, Customizer.withDefaults())
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain appChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/secure/**").hasAuthority("SCOPE_demo.read") // scope claim -> SCOPE_ authority
                .anyRequest().permitAll())
            // Stateless JSON API with bearer tokens: no session cookies, so CSRF protection isn't needed.
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // "Validate incoming JWTs": missing/invalid token -> 401, valid token but wrong scope -> 403.
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
