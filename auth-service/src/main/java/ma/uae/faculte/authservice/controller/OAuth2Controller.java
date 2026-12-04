
package ma.uae.faculte.authservice.controller;

import ma.uae.faculte.authservice.dto.LoginRequest;
import ma.uae.faculte.authservice.dto.RefreshRequest;
import ma.uae.faculte.authservice.dto.TokenResponse;
import ma.uae.faculte.authservice.service.TokenService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class OAuth2Controller {

    private final AuthenticationManager authManager;
    private final TokenService tokens;
    private final UserDetailsService userDetailsService;

    public OAuth2Controller(
            AuthenticationManager authManager,
            TokenService tokens,
            UserDetailsService userDetailsService) {
        this.authManager = authManager;
        this.tokens = tokens;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(), request.password()));

            List<String> roles = authentication.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            String accessToken = tokens.generateAccessToken(
                    authentication.getName(), roles);

            String refreshToken = tokens.generateRefreshToken(
                    authentication.getName());

            return new TokenResponse(
                    "Bearer", accessToken, refreshToken, 900);

        } catch (org.springframework.security.core.AuthenticationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Identifiants invalides");
        }
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        try {
            String username = tokens.validateRefreshToken(
                    request.refreshToken());

            UserDetails user =
                    userDetailsService.loadUserByUsername(username);

            List<String> roles = user.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            String accessToken = tokens.generateAccessToken(username, roles);
            String refreshToken = tokens.generateRefreshToken(username);

            return new TokenResponse(
                    "Bearer", accessToken, refreshToken, 900);

        } catch (JwtException | IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Refresh token invalide");
        }
    }
}
