# Google 로그인 연동

2026-11-02 기준으로 일반 웹 로그인과 Chrome 확장 프로그램 로그인을 분리한다.

## 일반 웹 로그인

일반 프론트는 Google SDK에서 받은 인가 코드와 그 코드를 발급할 때 사용한 redirectUri를 백엔드에 전달한다.

```http
POST /api/auth/google
Content-Type: application/json
```

```json
{
  "code": "Google authorization code",
  "redirectUri": "http://localhost:3000/auth/callback"
}
```

성공하면 응답 본문에 UserResponse, Authorization 헤더에 서비스 Access JWT, HttpOnly 쿠키에 Refresh Token이 반환된다. Google code는 한 번만 사용할 수 있으므로 같은 요청을 자동 재시도하지 않는다.

`redirectUri`는 프론트가 Google 인가 코드를 발급받을 때 사용한 값과 정확히 같아야 하고 Google 콘솔의 승인된 리다이렉트 URI에 등록되어야 한다. Google client secret은 백엔드에만 둔다.

## Chrome 확장 프로그램 로그인

확장 프로그램은 일반 로그인 POST를 사용하지 않는다. 백엔드 콜백, 서버 state, Google PKCE, 확장 PKCE와 일회용 교환 코드를 사용하는 별도 흐름이다. [확장 로그인 가이드](extension-login.md)를 따른다.

```dotenv
# 확장 로그인에서 Google이 호출할 백엔드 콜백
GOOGLE_REDIRECT_URI=https://api.example.com/api/auth/google/callback

# chrome.identity.getRedirectURL("auth") 결과
AUTH_EXTENSION_REDIRECT_URIS=https://<확장ID>.chromiumapp.org/auth
```

빌드·테스트 및 실제 Google 로그인은 실행하지 않았다.
