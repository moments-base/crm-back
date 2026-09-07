# B2B CRM Backend (mvp-back)

Java 26, Spring Boot 4, Gradle, H2 Database, Lombok, SpringDoc OpenAPI 기반의 B2B CRM 백엔드 REST API 서버입니다.

---

## 1. 기술 스택
- Language: Java 26
- Framework: Spring Boot 4.0.8
- Build Tool: Gradle 9.7.1
- Database: H2 In-Memory Database (`jdbc:h2:mem:crmdb`)
- Documentation: SpringDoc OpenAPI 3.0 (Swagger UI)
- Libraries: Spring Data JPA, Lombok, Jackson

---

## 2. 패키지 아키텍처

```
src/main/java/com/crm/back/
├── BackApplication.java
├── config/                         # WebMvc, OpenApi, DataInitializer
├── data/                           # 영속성 계층 (core와 동일 레벨)
│   ├── entity/                     # JPA 엔티티 (Activity, Deal, Organization 등)
│   └── repository/                 # Spring Data JPA 리포지토리
└── core/                           # 도메인 비즈니스 & 프레젠테이션 계층
    ├── deal/
    │   ├── controller/             # DealController & Request DTOs (동일 계층)
    │   └── service/                # DealService
    ├── organization/
    │   ├── controller/             # OrganizationController & DTOs
    │   └── service/                # CustomerService
    ├── activity/
    │   ├── controller/             # ActivityController & DTOs
    │   └── service/                # ActivityService
    └── crm/
        ├── controller/             # CrmController & DTOs
        └── service/                # CrmBootstrapService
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
