
package com.faculte.securityservice.controller;

import com.faculte.securityservice.dto.LoginRequest;
import com.faculte.securityservice.dto.RefreshRequest;
import com.faculte.securityservice.dto.TokenResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class OAuth2_Controller {
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    public OAuth2_Controller(
            AuthenticationManager authenticationManager,
            JwtEncoder jwtEncoder,
            JwtDecoder jwtDecoder) {

        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
    }
    // Authentification et génération des tokens
    @PostMapping("/Login")
    public ResponseEntity<TokenResponse> login(
            @RequestBody LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()));
        Instant now = Instant.now();
        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        // Création de l'Access Token
        JwtClaimsSet accessClaims = JwtClaimsSet.builder()
                .issuer("security-service")
                .subject(authentication.getName())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .claim("roles", roles)
                .claim("token_type", "access")
                .build();

        String accessToken = jwtEncoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(SignatureAlgorithm.RS256).build(),
                        accessClaims
                )
        ).getTokenValue();

        // Création du Refresh Token
        JwtClaimsSet refreshClaims = JwtClaimsSet.builder()
                .issuer("security-service")
                .subject(authentication.getName())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(86400))
                .claim("token_type", "refresh")
                .build();

        String refreshToken = jwtEncoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(SignatureAlgorithm.RS256).build(),
                        refreshClaims
                )
        ).getTokenValue();

        return ResponseEntity.ok(
                new TokenResponse(accessToken, refreshToken)
        );
    }

    // Renouvellement de l'Access Token
    @PostMapping("/RefreToken")
    public ResponseEntity<TokenResponse> refreshToken(
            @RequestBody RefreshRequest request) {
        try {
            Jwt jwt = jwtDecoder.decode(request.getRefreshToken());

            if (!"refresh".equals(jwt.getClaimAsString("token_type"))) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid refresh token");}
            Instant now = Instant.now();

            String username = jwt.getSubject();

            JwtClaimsSet accessClaims = JwtClaimsSet.builder()
                    .issuer("security-service")
                    .subject(username)
                    .issuedAt(now)
                    .expiresAt(now.plusSeconds(900))
                    .claim("token_type", "access")
                    .build();

            String newAccessToken = jwtEncoder.encode(
                    JwtEncoderParameters.from(
                            JwsHeader.with(SignatureAlgorithm.RS256).build(),
                            accessClaims
                    )
            ).getTokenValue();

            return ResponseEntity.ok(
                    new TokenResponse(newAccessToken, request.getRefreshToken())
            );

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired refresh token"
            );
        }
    }
}
