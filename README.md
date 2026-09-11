# B2B CRM Backend (mvp-back)

Java 26, Spring Boot 4, Gradle, H2 Database, Lombok, SpringDoc OpenAPI 기반의 B2B CRM 백엔드 REST API 서버입니다.

---

## 1. 기술 스택
- Language: Java 26
- Framework: Spring Boot 4.0.8
- Build Tool: Gradle 9.7.1
- Database: H2 In-Memory Database (`jdbc:h2:mem:crmdb`)
- Documentation: SpringDoc OpenAPI 3.0 (Swagger UI)
- Libraries: Spring Data JPA, Lombok, Jackson, JJWT (io.jsonwebtoken)

---

## 2. 패키지 아키텍처

```
src/main/java/com/crm/back/
├── BackApplication.java
├── config/                         # WebMvc, OpenApi, DataInitializer, Exception
├── data/                           # 영속성 계층
│   ├── entity/                     # JPA 엔티티 (User, RefreshToken, Customer, Role, BaseEntity)
│   └── repository/                 # Spring Data JPA 리포지토리 (UserRepository, RefreshTokenRepository 등)
└── core/                           # 도메인 비즈니스 & 프레젠테이션 계층
    ├── auth/                       # 인증 & 구글 소셜 로그인
    │   ├── controller/             # AuthController
    │   ├── service/                # AuthService, GoogleOAuthClient
    │   ├── jwt/                    # JwtTokenProvider
    │   ├── dto/                    # GoogleLoginRequest, UserResponse 등
    │   └── util/                   # CookieUtils
    └── customer/                   # 고객 관리
        ├── controller/             # CustomerController & DTOs
        └── service/                # CustomerService
```

---

## 3. 실행 방법

```bash
./gradlew.bat bootRun
```

- 서버 주소: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI 3.0 JSON**: `http://localhost:8080/api-docs`
- **H2 콘솔**: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:crmdb`
  - Username: `sa`
  - Password: (빈 값)

---

## 4. 빌드 방법
```bash
./gradlew.bat assemble
```

---

## 5. 인증 API (Google OAuth2 & JWT)

| Method | URI | 설명 | 인증/파라미터 |
|---|---|---|---|
| `POST` | `/api/auth/google` | Google 인가 코드로 로그인 및 토큰 발급 | Body: `{"code": "..."}` |
| `GET` | `/api/auth/google/callback` | OAuth2 리다이렉트 콜백 로그인 | Query: `?code=...` |
| `POST` | `/api/auth/refresh` | Refresh Token으로 Access Token 재발급 | Cookie: `refreshToken` |
| `POST` | `/api/auth/logout` | 로그아웃 및 Refresh Token 만료 | Cookie: `refreshToken` |
| `GET` | `/api/auth/me` | 현재 로그인 사용자 정보 조회 | Header: `Authorization: Bearer <token>` |

- **Access Token**: HTTP 응답 헤더 `Authorization: Bearer <token>`에 포함
- **Refresh Token**: HTTP 응답 `Set-Cookie` (`HttpOnly; Path=/; SameSite=Lax`)에 포함

