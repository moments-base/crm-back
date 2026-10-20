package com.crm.back.secret.filter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import com.crm.back.config.exception.ErrorResponse;
import com.crm.back.secret.dto.AuthMemberData;
import com.crm.back.secret.jwt.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String LOGIN_MEMBER = "loginMember";
    private static final String GMAIL_PUSH_PATH = "/api/mail/google/push";

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return GMAIL_PUSH_PATH.equals(request.getServletPath());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String token = resolveToken(request);

        if (StringUtils.hasText(token)) {
            if (jwtTokenProvider.validateToken(token)) {
                AuthMemberData member = jwtTokenProvider.getAuthMemberFromToken(token);

                request.setAttribute(LOGIN_MEMBER, member);
                log.debug("JWT 인증 성공 - Member ID: {}, Email: {}, Role: {}", member.id(), member.email(), member.role());
            } else if (jwtTokenProvider.isTokenExpired(token)) {
                log.warn("만료된 JWT 토큰입니다: {}", request.getRequestURI());
                sendErrorResponse(request, response, HttpStatus.UNAUTHORIZED, "만료된 JWT 토큰입니다.");
                return;
            } else {
                log.warn("유효하지 않거나 손상된 JWT 토큰입니다: {}", request.getRequestURI());
                sendErrorResponse(request, response, HttpStatus.FORBIDDEN, "유효하지 않거나 손상된 JWT 토큰입니다.");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private void sendErrorResponse(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String message
    ) throws IOException {
        String origin = request.getHeader(HttpHeaders.ORIGIN);

        if (origin != null && (allowedOrigins.contains(origin) || allowedOrigins.contains("*"))) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "*");
            response.setHeader("Access-Control-Expose-Headers", "Authorization");
        }

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .build();

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}
