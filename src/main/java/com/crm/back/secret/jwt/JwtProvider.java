package com.crm.back.secret.jwt;

import com.crm.back.config.exception.ForbiddenException;
import com.crm.back.config.exception.OAuthException;
import com.crm.back.data.entity.basic.Member;
import com.crm.back.data.entity.basic.Role;
import com.crm.back.secret.AuthMemberData;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtProvider {

    private static final long GMAIL_OAUTH_STATE_EXPIRATION = 10 * 60 * 1000L;

    private final JwtProperties properties;

    @Getter
    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(Member member) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + properties.accessTokenExpiration());

        return Jwts.builder()
                .subject(member.getId().toString())
                .claim("type", "access")
                .claim("email", member.getEmail())
                .claim("name", member.getName())
                .claim("role", member.getRole().name())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(Member member) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + properties.refreshTokenExpiration());

        return Jwts.builder()
                .subject(member.getId().toString())
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public String generateGmailOAuthState() {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + GMAIL_OAUTH_STATE_EXPIRATION);

        return Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .claim("type", "gmail_oauth_state")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public void validateGmailOAuthState(String state) {
        try {
            Claims claims = parseClaims(state);
            boolean valid = "gmail_oauth_state".equals(claims.get("type", String.class));

            if (!valid) {
                throw new OAuthException("유효하지 않은 Gmail OAuth state입니다.");
            }
        } catch (JwtException | IllegalArgumentException e) {
            throw new OAuthException("만료되었거나 유효하지 않은 Gmail OAuth state입니다.", e);
        }
    }

    public void validRefreshToken(String refreshTokenValue) {
        if (refreshTokenValue == null || refreshTokenValue.isBlank()) {
            throw new OAuthException("Refresh Token이 존재하지 않습니다.");
        }

        if (isTokenExpired(refreshTokenValue)) {
            throw new ForbiddenException("만료된 Refresh Token입니다. 다시 로그인해 주세요.");
        }

        if (!validateRefreshToken(refreshTokenValue)) {
            throw new OAuthException("유효하지 않거나 손상된 Refresh Token입니다.");
        }
    }

    public boolean validateRefreshToken(String token) {
        return validateTokenType(token, "refresh");
    }

    public boolean validateAccessToken(String token) {
        return validateTokenType(token, "access");
    }

    private boolean validateTokenType(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            return expectedType.equals(claims.get("type", String.class));
        } catch (SecurityException | MalformedJwtException | ExpiredJwtException
                 | UnsupportedJwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        } catch (SecurityException | MalformedJwtException | UnsupportedJwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public AuthMemberData getAuthMemberFromToken(String token) {
        Claims claims = parseClaims(token);
        String roleStr = claims.get("role", String.class);
        Role role = roleStr != null ? Role.valueOf(roleStr) : Role.ROLE_MEMBER;

        return AuthMemberData.builder()
                .id(UUID.fromString(claims.getSubject()))
                .email(claims.get("email", String.class))
                .name(claims.get("name", String.class))
                .role(role)
                .build();
    }

    public long getRefreshTokenExpiration() {
        return this.properties.refreshTokenExpiration();
    }
}
