package com.crm.back.core.auth.controller;

import com.crm.back.core.auth.dto.GoogleLoginRequest;
import com.crm.back.core.auth.dto.GoogleTokenResponse;
import com.crm.back.core.auth.dto.GoogleUserInfo;
import com.crm.back.core.auth.client.GoogleOAuthClient;
import com.crm.back.core.auth.util.CookieUtils;
import com.crm.back.data.repository.MemberRepository;
import com.crm.back.data.repository.RefreshTokenRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.crm.back.secret.filter.JwtAuthenticationFilter;

@SpringBootTest
class AuthControllerTest {

    @TestConfiguration
    static class MockConfig {
        @Bean
        @Primary
        public GoogleOAuthClient googleOAuthClient() {
            return Mockito.mock(GoogleOAuthClient.class);
        }
    }

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GoogleOAuthClient googleOAuthClient;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private com.crm.back.secret.jwt.JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .addFilter(jwtAuthenticationFilter)
                .build();
        refreshTokenRepository.deleteAll();
        memberRepository.deleteAll();

        GoogleTokenResponse tokenResponse = GoogleTokenResponse.builder()
                .accessToken("mock-google-access-token")
                .expiresIn(3600)
                .tokenType("Bearer")
                .idToken("mock-id-token")
                .build();

        GoogleUserInfo userInfo = GoogleUserInfo.builder()
                .sub("google-sub-123456")
                .email("testuser@gmail.com")
                .name("구글사용자")
                .picture("https://lh3.googleusercontent.com/photo.jpg")
                .emailVerified(true)
                .build();

        given(googleOAuthClient.getGoogleToken(anyString(), nullable(String.class)))
                .willReturn(tokenResponse);
        given(googleOAuthClient.getGoogleUserInfo(anyString()))
                .willReturn(userInfo);
    }

    @Test
    @DisplayName("POST /api/auth/google - 인가 코드로 로그인 시 Header에 JWT, Cookie에 RefreshToken 발급")
    void testGoogleLoginViaPost() throws Exception {
        GoogleLoginRequest request = GoogleLoginRequest.builder()
                .code("sample-google-auth-code")
                .build();

        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.AUTHORIZATION, startsWith("Bearer ")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("refreshToken=")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(jsonPath("$.email").value("testuser@gmail.com"))
                .andExpect(jsonPath("$.name").value("구글사용자"))
                .andExpect(jsonPath("$.provider").value("GOOGLE"));
    }

    @Test
    @DisplayName("POST /api/auth/refresh - RefreshToken 쿠키로 토큰 갱신 시 새 JWT와 회전된 쿠키 발급")
    void testTokenRefresh() throws Exception {
        // 1. Google 로그인 수행하여 RefreshToken 쿠키 획득
        GoogleLoginRequest loginRequest = GoogleLoginRequest.builder()
                .code("sample-code")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        Cookie refreshCookie = loginResult.getResponse().getCookie(CookieUtils.REFRESH_TOKEN_COOKIE_NAME);
        assertThat(refreshCookie).isNotNull();

        // 2. Refresh 요청
        mockMvc.perform(post("/api/auth/refresh")
                        .cookie(refreshCookie))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.AUTHORIZATION, startsWith("Bearer ")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("refreshToken=")))
                .andExpect(jsonPath("$.email").value("testuser@gmail.com"));
    }

    @Test
    @DisplayName("POST /api/auth/logout - 로그아웃 시 쿠키 만료(Max-Age=0) 처리")
    void testLogout() throws Exception {
        // 1. Google 로그인
        GoogleLoginRequest loginRequest = GoogleLoginRequest.builder()
                .code("sample-code")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        Cookie refreshCookie = loginResult.getResponse().getCookie(CookieUtils.REFRESH_TOKEN_COOKIE_NAME);

        // 2. 로그아웃 요청
        mockMvc.perform(post("/api/auth/logout")
                        .cookie(refreshCookie))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));
    }

    @Test
    @DisplayName("GET /api/auth/me - Authorization 헤더의 JWT로 사용자 정보 조회")
    void testGetCurrentUser() throws Exception {
        // 1. Google 로그인하여 JWT 발급
        GoogleLoginRequest loginRequest = GoogleLoginRequest.builder()
                .code("sample-code")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String authHeader = loginResult.getResponse().getHeader(HttpHeaders.AUTHORIZATION);
        assertThat(authHeader).isNotNull();

        // 2. 내 정보 조회
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, authHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("testuser@gmail.com"))
                .andExpect(jsonPath("$.name").value("구글사용자"));
    }

    @Test
    @DisplayName("GET /api/auth/me - 토큰 없이 접근 시 401 UNAUTHORIZED 반환")
    void testGetCurrentUserWithoutToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/auth/me - 유효하지 않은 토큰으로 접근 시 401 UNAUTHORIZED 반환")
    void testGetCurrentUserWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-tampered-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/auth/admin-check - 일반 회원(ROLE_MEMBER) 접근 시 403 FORBIDDEN 반환")
    void testAdminCheckForbiddenForRegularUser() throws Exception {
        // 1. Google 로그인 (기본 ROLE_MEMBER)
        GoogleLoginRequest loginRequest = GoogleLoginRequest.builder()
                .code("sample-code")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String authHeader = loginResult.getResponse().getHeader(HttpHeaders.AUTHORIZATION);

        // 2. 관리자 전용 API 접근 -> 403 Forbidden
        mockMvc.perform(get("/api/auth/admin-check")
                        .header(HttpHeaders.AUTHORIZATION, authHeader))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("관리자 권한이 필요한 기능입니다."));
    }

    @Test
    @DisplayName("GET /api/auth/admin-check - 관리자(ROLE_ADMIN) 접근 시 200 OK 반환")
    void testAdminCheckSuccessForAdminUser() throws Exception {
        // 1. Google 로그인
        GoogleLoginRequest loginRequest = GoogleLoginRequest.builder()
                .code("sample-code")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String authHeader = loginResult.getResponse().getHeader(HttpHeaders.AUTHORIZATION);

        // 2. 회원을 ROLE_ADMIN으로 업데이트 및 관리자 토큰 발급
        com.crm.back.data.entity.Member member = memberRepository.findByEmail("testuser@gmail.com").orElseThrow();
        com.crm.back.data.entity.Member adminMember = com.crm.back.data.entity.Member.builder()
                .id(member.getId())
                .email(member.getEmail())
                .name(member.getName())
                .picture(member.getPicture())
                .provider(member.getProvider())
                .providerId(member.getProviderId())
                .role(com.crm.back.data.entity.Role.ROLE_ADMIN)
                .build();
        memberRepository.save(adminMember);

        String adminAuthHeader = "Bearer " + jwtTokenProvider.generateAccessToken(adminMember);

        // 3. 관리자 전용 API 접근 -> 200 OK
        mockMvc.perform(get("/api/auth/admin-check")
                        .header(HttpHeaders.AUTHORIZATION, adminAuthHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_ADMIN"));
    }
}
