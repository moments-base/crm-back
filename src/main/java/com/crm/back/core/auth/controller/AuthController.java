package com.crm.back.core.auth.controller;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.core.auth.controller.dto.AuthResult;
import com.crm.back.core.auth.controller.dto.GoogleLoginRequest;
import com.crm.back.core.auth.controller.dto.UserResponse;
import com.crm.back.core.auth.controller.dto.UserUpdateRequest;
import com.crm.back.core.auth.service.AuthService;
import com.crm.back.core.auth.util.CookieUtils;
import com.crm.back.secret.AuthMember;
import com.crm.back.secret.AuthMemberData;
import com.crm.back.secret.jwt.JwtProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth API", description = "구글 소셜 로그인 및 JWT 토큰 관리 API")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtProvider jwtProvider;

    @Value("${auth.cookie.secure}")
    private boolean secureRefreshCookie;

    @Operation(
            summary = "Google 소셜 로그인 (JSON Request)",
            description = "프론트엔드에서 전달받은 Google 인가 코드(code)로 소셜 로그인을 진행합니다. "
                    + "응답 Header에 JWT Access Token이 발급되고, Set-Cookie에 HttpOnly Refresh Token이 설정됩니다."
    )
    @ApiResponse(
            responseCode = "200",
            description = "로그인 성공",
            headers = {
                    @Header(name = HttpHeaders.AUTHORIZATION, description = "Bearer <Access Token (JWT)>", schema = @Schema(type = "string")),
                    @Header(name = HttpHeaders.SET_COOKIE, description = "refreshToken=<Refresh Token>; HttpOnly; Path=/; SameSite=Lax", schema = @Schema(type = "string"))
            }
    )
    @PostMapping("/google")
    public ResponseEntity<UserResponse> loginWithGoogle(
            @Valid @RequestBody GoogleLoginRequest dto
    ) {
        AuthResult result = authService.loginWithGoogle(dto.code(), dto.redirectUri());
        ResponseCookie cookie = CookieUtils.createRefreshTokenCookie(
                result.getRefreshToken(),
                jwtProvider.getRefreshTokenExpiration() / 1000,
                secureRefreshCookie
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + result.getAccessToken())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(result.getUser());
    }

    @Operation(
            summary = "토큰 재발급 (Refresh Token)",
            description = "쿠키에 저장된 Refresh Token을 검증하여 새로운 Access Token과 회전된 Refresh Token을 발급합니다."
    )
    @ApiResponse(
            responseCode = "200",
            description = "토큰 재발급 성공",
            headers = {
                    @Header(name = HttpHeaders.AUTHORIZATION, description = "Bearer <New Access Token (JWT)>", schema = @Schema(type = "string")),
                    @Header(name = HttpHeaders.SET_COOKIE, description = "refreshToken=<New Refresh Token>; HttpOnly; Path=/; SameSite=Lax", schema = @Schema(type = "string"))
            }
    )
    @ApiResponse(responseCode = "401", description = "Refresh Token 누락 또는 유효하지 않음")
    @ApiResponse(responseCode = "403", description = "Refresh Token 만료")
    @PostMapping("/refresh")
    public ResponseEntity<UserResponse> refresh(
            @CookieValue(name = CookieUtils.REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshToken
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new OAuthException("쿠키에 Refresh Token이 존재하지 않습니다.");
        }

        AuthResult result = authService.refreshToken(refreshToken);
        ResponseCookie cookie = CookieUtils.createRefreshTokenCookie(
                result.getRefreshToken(),
                jwtProvider.getRefreshTokenExpiration() / 1000,
                secureRefreshCookie
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + result.getAccessToken())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(result.getUser());
    }

    @Operation(
            summary = "로그아웃",
            description = "DB의 Refresh Token을 삭제하고 클라이언트 브라우저의 Refresh Token 쿠키를 만료 처리합니다."
    )
    @ApiResponse(responseCode = "204", description = "로그아웃 성공")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = CookieUtils.REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshToken
    ) {
        authService.logout(refreshToken);
        ResponseCookie deleteCookie = CookieUtils.deleteRefreshTokenCookie(secureRefreshCookie);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .build();
    }

    @Operation(
            summary = "현재 로그인 사용자 정보 조회",
            description = "요청 헤더의 JWT Bearer 토큰을 검증하여 현재 로그인된 사용자의 프로필 정보를 조회합니다."
    )
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiResponse(responseCode = "401", description = "인증 실패")
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthMember AuthMemberData member
    ) {
        return ResponseEntity.ok(authService.getCurrentUser(member.id()));
    }

    @Operation(summary = "현재 사용자 정보 수정")
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            @AuthMember AuthMemberData member,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return ResponseEntity.ok(authService.updateCurrentUser(member.id(), request));
    }

    @Operation(summary = "현재 사용자 삭제")
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteCurrentUser(
            @AuthMember AuthMemberData member
    ) {
        authService.deleteCurrentUser(member.id());
        ResponseCookie deleteCookie = CookieUtils.deleteRefreshTokenCookie(secureRefreshCookie);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .build();
    }
}
