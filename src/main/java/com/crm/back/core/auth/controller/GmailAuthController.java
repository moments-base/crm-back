package com.crm.back.core.auth.controller;

import com.crm.back.core.auth.controller.dto.AuthResult;
import com.crm.back.core.auth.controller.dto.GmailAuthorizationUrlResponse;
import com.crm.back.core.auth.controller.dto.GmailConnectRequest;
import com.crm.back.core.auth.controller.dto.UserResponse;
import com.crm.back.core.auth.service.GmailAuthService;
import com.crm.back.core.auth.util.CookieUtils;
import com.crm.back.secret.jwt.JwtProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Gmail Auth API", description = "Gmail 전송 권한 연동 API")
@RestController
@RequestMapping("/api/auth/google/gmail")
@RequiredArgsConstructor
public class GmailAuthController {

    private final GmailAuthService gmailAuthService;
    private final JwtProvider jwtProvider;

    @Value("${auth.cookie.secure}")
    private boolean secureRefreshCookie;

    @Operation(summary = "Gmail 전송 권한 요청 URL 생성")
    @GetMapping("/authorization-url")
    public ResponseEntity<GmailAuthorizationUrlResponse> getGmailAuthorizationUrl() {
        return ResponseEntity.ok(gmailAuthService.getAuthorizationUrl());
    }

    @Operation(summary = "Gmail 전송 권한 연동 완료")
    @PostMapping("/connect")
    public ResponseEntity<UserResponse> connectGmail(
            @Valid @RequestBody GmailConnectRequest request
    ) {
        AuthResult result = gmailAuthService.connect(request);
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
}
