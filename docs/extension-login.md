# Chrome 확장 프로그램 로그인

2026-11-02. Google 인증은 백엔드에서 진행하고 확장에는 60초 유효 일회용 교환 코드만 전달한다. 웹 로그인 `/api/auth/google`도 계속 사용할 수 있다.

## 설정

확장 프로그램의 `chrome.identity.getRedirectURL("auth")` 결과를 서버에 **그대로** 등록한다. Chrome 확장 ID는 32자리 a~p 문자이며 개발·배포 ID가 다르면 각각 등록한다.

```dotenv
GOOGLE_REDIRECT_URI=https://api.example.com/api/auth/google/callback
AUTH_EXTENSION_REDIRECT_URIS=https://<실제확장ID>.chromiumapp.org/auth
AUTH_COOKIE_SECURE=true
```

`AUTH_EXTENSION_REDIRECT_URIS`는 콤마로 복수 URL을 등록할 수 있다. 비워 두면 확장 로그인을 허용하지 않는다. query/fragment/사용자 정보/명시적 포트가 없는 HTTPS chromiumapp.org URL만 허용한다. Google 콘솔에는 위 **백엔드 콜백**을 승인된 redirect URI로 등록한다.

Spring CORS에서 요청 Origin을 검사하는 환경이라면 `CORS_ALLOWED_ORIGINS`에 정확한 `chrome-extension://<실제확장ID>`를 추가한다. 와일드카드는 사용하지 않는다. 로컬 HTTP 개발에서는 백엔드 URL과 GOOGLE_REDIRECT_URI를 localhost로 맞추고 AUTH_COOKIE_SECURE=false로 설정한다.

Manifest V3에 `identity`, `storage` 권한과 실제 API 호스트를 등록한다.

```json
{
  "permissions": ["identity", "storage"],
  "host_permissions": ["https://api.example.com/*"]
}
```

Gmail 읽기 권한이나 Google client secret은 확장에 필요하지 않다. Chrome 로그인 API 동작은 [Identity API 문서](https://developer.chrome.com/docs/extensions/reference/api/identity)를 따른다.

## 서비스 워커 로그인 함수

다음 함수는 로그인 버튼에서 워커 메시지로 호출한다. 메시지 핸들러는 발신자가 자신의 확장 팝업인지 검사한다. Gmail 콘텐츠 스크립트에 토큰을 반환하지 않는다. 로그인 UI에는 반환된 user만 전달한다.

```javascript
const API_BASE = "https://api.example.com";
let loginInProgress = false;

function base64url(bytes) {
  return btoa(String.fromCharCode(...bytes))
    .replaceAll("+", "-").replaceAll("/", "_").replace(/=+$/, "");
}

async function login() {
  if (loginInProgress) throw new Error("LOGIN_IN_PROGRESS");
  loginInProgress = true;
  try {
    const redirectUri = chrome.identity.getRedirectURL("auth");
    const state = base64url(crypto.getRandomValues(new Uint8Array(32)));
    const codeVerifier = base64url(crypto.getRandomValues(new Uint8Array(32)));
    const codeChallenge = base64url(new Uint8Array(await crypto.subtle.digest(
      "SHA-256", new TextEncoder().encode(codeVerifier)
    )));
    await chrome.storage.session.set({ pendingLogin: { state, codeVerifier, redirectUri } });

    const start = new URL(`${API_BASE}/api/auth/google/extension`);
    start.searchParams.set("redirectUri", redirectUri);
    start.searchParams.set("state", state);
    start.searchParams.set("codeChallenge", codeChallenge);
    const callback = await chrome.identity.launchWebAuthFlow({
      url: start.href, interactive: true
    });
    if (!callback) throw new Error("LOGIN_CANCELLED");
    const result = new URL(callback);
    const expected = new URL(redirectUri);
    if (result.origin !== expected.origin || result.pathname !== expected.pathname
        || result.username || result.password || result.hash
        || result.searchParams.get("state") !== state) {
      throw new Error("INVALID_LOGIN_CALLBACK");
    }
    if (result.searchParams.has("error")) throw new Error("LOGIN_CANCELLED");
    const code = result.searchParams.get("code");
    if (!code || !/^[A-Za-z0-9_-]{43}$/.test(code)) throw new Error("MISSING_LOGIN_CODE");

    const response = await fetch(`${API_BASE}/api/auth/extension/exchange`, {
      method: "POST",
      credentials: "include",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ code, codeVerifier, redirectUri })
    });
    if (!response.ok) throw new Error(`LOGIN_EXCHANGE_FAILED_${response.status}`);
    const data = await response.json();
    if (data.tokenType !== "Bearer" || !data.accessToken) throw new Error("INVALID_TOKEN_RESPONSE");
    await chrome.storage.session.set({
      accessToken: data.accessToken,
      expiresAt: Date.now() + data.expiresIn * 1000,
      user: data.user
    });
    return data.user;
  } finally {
    loginInProgress = false;
    await chrome.storage.session.remove("pendingLogin");
  }
}
```

state와 PKCE 값은 확장 코드가 자동 생성하는 보안 값이다. 사용자가 입력하는 정보는 없고, Google code를 확장이 수신하지 않는다. 로그인은 fetch가 아니라 launchWebAuthFlow로 시작하고, **교환만 POST fetch**로 호출한다.

응답 예시:

```json
{
  "accessToken": "서비스 JWT",
  "tokenType": "Bearer",
  "expiresIn": 3590,
  "user": { "id": "회원 UUID" }
}
```

expiresIn은 교환 시점 JWT의 남은 초다. user에는 기존 UserResponse 필드가 포함된다. Refresh Token은 JSON에 포함하지 않는다. Access JWT는 이후 메일 API의 Authorization 헤더에 사용한다.

`chrome.storage.session`은 기본적으로 콘텐츠 스크립트에 노출되지 않는다. 접근을 열지 않고 토큰을 DOM·URL·로그에 남기지 않는다. [Storage API 문서](https://developer.chrome.com/docs/extensions/reference/api/storage)

## 갱신·로그아웃·실패 처리

- 교환은 기존 로그인 쿠키가 없어도 codeVerifier로 검증한다. 응답 쿠키 저장을 위해 credentials: include를 사용한다.
- JWT 만료 시 `/api/auth/refresh`에 POST + credentials: include로 요청하고 응답 Authorization 헤더를 저장한다. 만료 JWT를 이 요청 헤더에 첨부하지 않는다. 갱신은 동시에 한 번만 실행한다.
- 쿠키 정책 때문에 갱신이 실패하면 login()을 다시 실행한다. 첫 JWT 획득에는 Refresh Token 쿠키 전송이 필수가 아니다.
- 로그아웃은 `/api/auth/logout` POST + credentials: include 후 session 저장소의 accessToken/expiresAt/user를 삭제한다. 쿠키가 전송되지 않으면 로컬 로그아웃만 된 것이며 서버 JWT 자체는 만료 전까지 유효할 수 있다.
- 400은 입력값·허용 URL 검증 실패, 교환의 401은 코드 만료·재사용·잘못된 verifier 또는 redirect URI다. 같은 코드를 반복 교환하지 않고 새 로그인으로 복구한다.
- Google 동의 취소는 검증된 확장 복귀 URL에 error=login_cancelled와 state로 전달한다. state 검증 실패나 서버 오류는 백엔드 오류 응답으로 남을 수 있어 로그인 창을 닫고 재시도할 수 있도록 안내한다.
- 코드 교환 성공 후 응답이 유실되면 같은 코드를 재사용할 수 없다. 다시 로그인한다.

## 운영 범위

Google 로그인 진행 정보는 HttpSession, 일회용 코드는 해당 서버 인스턴스 메모리에 저장한다. 코드는 SHA-256 해시로 인덱싱하고 PKCE/redirect URI 검증과 소비를 동기화하며 60초 만료, 최대 10,000건 제한, 주기적인 만료 정리를 적용했다.

현재 구성은 단일 인스턴스를 기준으로 한다. 여러 인스턴스 운영에는 세션뿐 아니라 교환 코드도 공유 저장소로 옮기고 원자적으로 소비해야 한다. 서버 재시작 시 진행 중 로그인을 다시 시작한다. 응답 토큰은 교환 대기 동안 메모리에만 보관한다.

웹과 확장은 회원 기준 Refresh Token을 갱신하므로 다른 로그인으로 기존 Refresh Token이 바뀔 수 있다. 독립적인 기기별 세션은 별도 구현 범위다.

빌드·테스트 및 실제 Chrome/Google 계정 연동은 실행하지 않았다.
