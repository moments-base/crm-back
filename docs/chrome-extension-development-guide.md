# 메일 추적 Chrome 확장 프로그램 개발 가이드

작성 기준: 2026-10-31 현재 백엔드 코드. 생성·수정 API는 구현되어 있고, 이미지 바이트 반환과 확장 전용 로그인 연결은 추가 구현이 필요하다. 아래 예제는 서비스 JWT를 이미 확보한 상태에서 사용할 수 있다.

## 1. 사용자 식별 원칙

추적 이미지 소유자는 서비스에 로그인한 회원이다. Chrome 프로필 이메일이나 Gmail 화면의 이메일 주소로 회원을 결정하지 않는다.

확장 프로그램은 서비스 Access JWT를 생성 요청의 `Authorization: Bearer ...` 헤더에 넣는다. 서버는 JWT 검증 후 `@AuthMember AuthMemberData member`의 `member.id()`로 소유자를 저장한다. 요청 본문으로 전달된 userId를 신뢰하지 않는다.

Google OAuth 토큰과 서비스 JWT는 서로 다르다. `chrome.identity.getAuthToken()`으로 받은 Google 토큰을 백엔드 Bearer JWT로 사용할 수 없다. 또한 Chrome 계정과 현재 Gmail 계정, 서비스 로그인 계정은 서로 다를 수 있다. 확장 프로그램 팝업에 서비스 로그인 계정을 표시한다.

이번 기능에는 Gmail API 호출이나 `gmail.readonly`, `gmail.send`, `identity.email` 권한이 필요하지 않다. 확장 프로그램은 사용자가 추적을 활성화한 Gmail 작성창에서 제목과 본문을 읽어 수정 API로 전달하고, 편집기에 이미지 URL을 삽입한다. 수신자 수집은 포함하지 않는다. 제목·본문이 서비스에 저장된다는 사실을 사용자에게 안내한다.

## 2. 현재 백엔드 API

| API | 현재 동작 |
| --- | --- |
| `POST /api/auth/google` | `{ "code": "...", "redirectUri": "..." }`를 받아 로그인. 응답 본문은 UserResponse, Authorization 헤더는 Bearer JWT, Set-Cookie는 HttpOnly refreshToken |
| `GET /api/auth/me` | 서비스 Bearer JWT로 현재 회원 조회 |
| `POST /api/auth/refresh` | refreshToken 쿠키로 Access JWT 재발급 및 Refresh Token 회전 |
| `POST /api/auth/logout` | Refresh Token 삭제 및 쿠키 만료 |
| `POST /api/mailCampaign/images` | Bearer JWT 및 플랜 검사. 요청 본문 없이 회원 소유 Mail 생성. 201과 `{ "trackingId": "UUID" }` 반환 |
| `PATCH /api/mailCampaign/{trackingId}` | Bearer JWT 및 플랜·소유자 검사. JSON의 title/content 저장 후 204 반환 |
| `GET /api/mailCampaign/tracking-images/{trackingId}` | 로그인 파라미터 없이 메일 조회·조회수 증가 메서드 호출 후 204. 실제 이미지 반환은 미구현 |

생성 응답은 trackingId만 포함한다. 확장 프로그램이 고정된 API 주소와 trackingId로 이미지 URL을 조합한다. POST 경로는 `/images`, 공개 GET 경로는 `/tracking-images/{trackingId}`로 서로 다르다.

GET 서비스는 현재 `@Transactional(readOnly = true)` 안에서 `addViewCount()`를 호출한다. 조회수의 DB 반영을 보장하는 쓰기 처리와 동시 요청 시 증가 유실 방지가 필요하다. 현재 204 응답에는 이미지가 없으므로 실제 추적 기능이 완성된 상태로 안내하지 않는다.

현재 인증 실패는 경로에 따라 401 또는 403으로 반환될 수 있다. 모든 403을 토큰 만료로 간주하여 재시도하지 않는다.

## 3. 구성과 권한

구성은 `popup.html / popup.js`(로그인·상태 표시), `background.js`(인증·API 요청), `content.js`(Gmail 작성창 버튼·이미지 삽입)로 나눈다.

다음은 Manifest V3 예시다. example.com 주소는 실제 웹·API 도메인으로 교체한다. 참조한 JS/HTML 파일도 별도로 구현해야 한다.

```json
{
  "manifest_version": 3,
  "name": "CRM Mail Tracking",
  "version": "0.1.0",
  "permissions": ["storage", "identity"],
  "host_permissions": ["https://api.example.com/*"],
  "background": { "service_worker": "background.js", "type": "module" },
  "action": { "default_popup": "popup.html" },
  "content_scripts": [
    {
      "matches": ["https://mailCampaign.google.com/*"],
      "js": ["content.js"],
      "run_at": "document_idle"
    }
  ]
}
```

API 요청은 서비스 워커에서 실행한다. 콘텐츠 스크립트의 fetch는 Gmail 페이지 출처에 대한 제약을 받는다. 서비스 워커는 API 호스트 권한으로 외부 요청을 수행할 수 있다. [Chrome 네트워크 요청 문서](https://developer.chrome.com/docs/extensions/develop/concepts/network-requests)

Access JWT는 `chrome.storage.session`에 저장한다. 이 저장소는 기본적으로 콘텐츠 스크립트에 노출되지 않으며 브라우저 재시작 등으로 초기화된다. 콘텐츠 스크립트에 대한 접근을 열지 않는다. 토큰을 Gmail DOM, 페이지 localStorage, URL, 콘솔에 넣지 않는다. [Chrome Storage API](https://developer.chrome.com/docs/extensions/reference/api/storage)

## 4. 로그인 연결 설계 — 추가 구현 필요

기존 웹 Google 로그인을 재사용하고, 확장 프로그램에는 일회용 교환 코드를 전달하는 방식을 제안한다. 현재 웹 로그인 화면과 아래 연결 API의 존재는 확인되지 않았으므로 프론트엔드·백엔드 작업이 필요하다.

1. 사용자가 확장 팝업의 로그인 버튼을 누른다.
2. 워커는 임의의 state와 PKCE verifier를 만들고 session 저장소에 보관한다. verifier에서 S256 challenge를 만든다.
3. `chrome.identity.getRedirectURL("auth")`로 확장 리다이렉트 URL을 얻는다.
4. `chrome.identity.launchWebAuthFlow()`로 서비스의 확장 연결 페이지를 연다. 요청에는 state, redirect URI, challenge를 포함한다.
5. 서비스 웹 페이지에서 기존 Google 로그인 절차를 진행한다. 기존 `POST /api/auth/google`은 해당 서버 Google client ID에 맞게 발급된 인가 코드와 정확한 redirectUri를 사용한다.
6. 로그인한 웹 페이지가 서비스 JWT로 연결 코드 발급 API를 호출한다. 서버는 회원 ID, challenge, 허용된 확장 redirect URI, 만료 시간을 코드에 연결한다.
7. 웹 페이지는 확장 redirect URI로 `code`와 `state`만 전달한다. JWT 또는 Refresh Token은 URL에 넣지 않는다.
8. 워커는 반환 URL의 출처·경로 및 state를 검증하고 code와 verifier를 교환 API에 전달한다.
9. 서버는 코드 만료·일회성·PKCE·redirect URI를 검증하고 코드를 원자적으로 소모한 뒤 서비스 JWT를 발급한다.
10. 워커는 JWT를 저장하고 `GET /api/auth/me`로 로그인 상태를 표시한다. 임시 state와 verifier는 제거한다.

예시 신규 계약:

| 제안 API | 인증 및 역할 |
| --- | --- |
| `POST /api/auth/extension/authorize` | 로그인 웹의 Bearer JWT 필요. challenge, 허용된 redirectUri를 받아 유효기간 약 60초의 일회용 code 발급 |
| `POST /api/auth/extension/exchange` | code, verifier, redirectUri 검증. Authorization 헤더로 서비스 Access JWT 발급 |

서버에 개발용·운영용 확장 ID와 redirect URI를 정확히 등록한다. 임의 redirect URI는 허용하지 않는다. OAuth client secret과 JWT secret은 서버에만 둔다. 서비스 연결 단계의 PKCE와 Google 로그인 자체의 state 검증은 각각 수행해야 한다.

`launchWebAuthFlow`와 확장 전용 redirect URL의 동작은 [Chrome Identity API](https://developer.chrome.com/docs/extensions/reference/api/identity)를 따른다.

초기 버전은 JWT 만료 또는 브라우저 재시작 시 로그인 연결을 다시 진행하는 것으로 구현할 수 있다. 자동 로그인 유지가 필요하면 교환 API가 Refresh Token 쿠키도 발급하도록 별도로 설계한다. 현재 Refresh Token 저장 구조는 회원당 하나이므로 웹·확장의 갱신이 서로 영향을 줄 수 있다.

기존 쿠키 기반 refresh를 사용하는 경우 워커 fetch에 `credentials: "include"`를 지정하고, 여러 요청의 refresh는 하나로 합친다. 갱신 후 원래 요청은 최대 한 번만 재시도한다. 현재 쿠키는 SameSite=Lax이고 Secure 설정을 사용한다. 확장 호스트 권한·Chrome 쿠키 정책에 따른 전송 여부를 확인하고, 무조건 SameSite=None으로 변경하지 않는다. [Chrome 쿠키 문서](https://developer.chrome.com/docs/extensions/develop/concepts/storage-and-cookies)

## 5. 생성·본문 수정·이미지 호출 계약

생성 API:

```http
POST /api/mailCampaign/images
Authorization: Bearer <서비스 Access JWT>
```

```json
{
  "trackingId": "918dbba7-e4d8-4c47-a435-087191240af2"
}
```

요청 본문은 없다. `201 Created`로 반환하는 trackingId는 저장된 `Mail.id`이며 소유자는 인증된 회원이다. 서비스는 `MailTrackingIdResponse` DTO를 반환한다. 생성 직후 title/content는 null, viewCount는 0이다. `mails` 저장 구조는 V3 마이그레이션으로 정의되어 있으며 FK는 없다. userId나 JWT는 이미지 URL에 포함하지 않는다.

제목·본문 저장 요청:

```http
PATCH /api/mailCampaign/918dbba7-e4d8-4c47-a435-087191240af2
Authorization: Bearer <서비스 Access JWT>
Content-Type: application/json
```

```json
{
  "title": "서비스 도입 안내",
  "content": "안녕하세요. 요청하신 내용을 전달드립니다."
}
```

성공 응답은 `204 No Content`다. 응답에서 `response.json()`을 호출하지 않는다. title은 최대 255자이고 현재 DTO는 title/content의 null과 빈 문자열을 허용한다. **현재 PATCH 구현은 두 필드를 모두 대입하므로 생략한 필드는 null로 덮어쓴다. 항상 두 필드의 최신 값을 함께 보낸다.** 본문은 확장 프로그램에서 추적 이미지와 확장 UI를 제외한 일반 텍스트로 추출한다. 서버가 HTML을 텍스트로 자동 변환하지 않는다.

제목 길이 검증 실패는 400, 플랜 불충족은 402, 다른 회원의 메일 또는 없는 메일 수정은 현재 403이다. 권한·검증 실패에는 자동 갱신을 반복하지 않는다.

이미지 URL은 `https://api.example.com/api/mailCampaign/tracking-images/<trackingId>`로 만든다. 수신자의 메일 클라이언트 요청에는 JWT를 첨부하지 않는다. 현재 GET은 204를 반환한다. 추후 `200`, `Content-Type: image/gif`, 실제 1×1 투명 GIF 바이트와 캐시 억제 헤더를 반환하고 조회수를 안전하게 저장해야 한다. 이미지 호출로 회원 정보나 기록 목록을 반환하지 않는다.

## 6. 확장 프로그램의 요청·삽입 흐름

사용자가 Gmail 작성창에서 추적 버튼을 누르면 content.js가 워커에 `{ type: "CREATE_TRACKING_IMAGE" }`를 보낸다. 워커는 sender.id가 자신의 확장 ID인지, sender.url의 origin이 정확히 `https://mailCampaign.google.com`인지 검증한다. 전달받은 임의 URL을 대신 fetch하는 기능은 만들지 않는다.

워커에서 사용할 생성·수정 요청 예시:

```javascript
const API_BASE = "https://api.example.com";
const UUID_PATTERN = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

async function authHeaders() {
  const { accessToken } = await chrome.storage.session.get("accessToken");
  if (!accessToken) throw new Error("LOGIN_REQUIRED");
  return { Authorization: `Bearer ${accessToken}` };
}

async function createTrackingImage() {
  const response = await fetch(`${API_BASE}/api/mailCampaign/images`, {
    method: "POST",
    headers: await authHeaders(),
    credentials: "omit"
  });
  if (response.status !== 201) throw new Error(`CREATE_FAILED_${response.status}`);

  const { trackingId } = await response.json();
  if (typeof trackingId !== "string" || !UUID_PATTERN.test(trackingId)) {
    throw new Error("INVALID_TRACKING_ID");
  }
  return {
    trackingId,
    imageUrl: `${API_BASE}/api/mailCampaign/tracking-images/${trackingId}`
  };
}

async function updateMail(trackingId, title, content) {
  if (typeof trackingId !== "string" || !UUID_PATTERN.test(trackingId)) {
    throw new Error("INVALID_TRACKING_ID");
  }
  if (typeof title !== "string" || title.length > 255 || typeof content !== "string") {
    throw new Error("INVALID_MAIL_CONTENT");
  }
  const response = await fetch(`${API_BASE}/api/mailCampaign/${trackingId}`, {
    method: "PATCH",
    headers: { ...await authHeaders(), "Content-Type": "application/json" },
    credentials: "omit",
    body: JSON.stringify({ title, content })
  });
  if (response.status !== 204) throw new Error(`UPDATE_FAILED_${response.status}`);
}
```

위 함수는 메시지 핸들러에 연결해야 한다. 생성 메시지는 `CREATE_TRACKING_IMAGE`, 수정 메시지는 `{ type: "UPDATE_MAIL", trackingId, title, content }`로 정의할 수 있다. 두 메시지 모두 sender 검증을 수행하고, 임의 API 주소를 받지 않는다. 워커는 토큰을 포함하지 않는 결과만 콘텐츠 스크립트로 반환한다. 메시지 처리 실패는 사용자에게 로그인 필요 또는 생성·저장 실패로 표시한다.

작성창별 연동 순서:

1. 사용자가 추적을 활성화하면 POST를 한 번 호출하고 반환된 trackingId를 해당 작성창에 연결한다.
2. 제목·본문을 읽어 PATCH로 저장한다. POST에 제목·본문을 보내지 않는다.
3. trackingId로 만든 이미지 URL을 같은 작성창에 삽입한다. 실제 이미지 응답은 서버의 남은 구현이 완료되어야 한다.
4. 사용자가 내용을 바꾸면 변경을 모아 같은 trackingId에 PATCH한다. 요청은 작성창별로 직렬 처리하여 이전 내용이 뒤늦게 덮어쓰지 않게 한다.
5. 저장 실패 시 기존 trackingId를 유지하고 최신 제목·본문으로 PATCH를 재시도한다. 실패마다 새 메일을 만들지 않는다.

POST에는 중복 방지 키가 없다. 응답 유실 시 이미 생성되었을 가능성이 있으므로 무조건 자동 재시도하지 않는다. 작성창·계정별 추적 상태를 분리하고, 로그아웃이나 계정 변경 시 연결 상태를 정리한다. 초안 재열기 시 매핑을 복원하는 방식은 확장에서 별도로 구현해야 한다.

content.js는 사용자가 선택한 작성창 안에만 이미지 요소를 삽입한다. 여러 작성창을 구분하고 작성창별 중복 요청을 막는다. 이미지 요소는 DOM API로 생성하고 width/height를 1, alt를 빈 문자열로 설정한다. 서버 응답 문자열을 innerHTML에 그대로 넣지 않는다.

Gmail 편집기의 DOM 선택자는 공식 API가 아니므로 별도 어댑터로 격리한다. 현재 작성창의 제목·본문만 읽고 사용자에게 안내한 저장 동작에서 전송한다. 다른 작성창이나 메일함 내용을 읽지 않는다. 단순 DOM 삽입이 실제 발송 HTML에 보존되는지도 확인해야 한다. 발송 버튼은 자동으로 누르지 않는다.

발송 직전에 최신 내용을 저장할 수 있지만, 클릭 감지만으로 발송 성공을 확정할 수는 없다. 키보드 단축키·예약 발송·오프라인 상태도 고려해야 한다. 현재 API에는 발송 완료 확인 기능이 없으므로 PATCH 성공을 발송 성공으로 표시하지 않는다.

작성 중 이미지가 로딩되어도 서버에 요청이 들어올 수 있다. 따라서 생성·작성·미리보기 요청을 수신자 열람으로 확정하면 안 된다. 현재 범위에는 발송 완료 감지가 없으며, 이 구분이 필요하면 별도 활성화 흐름을 설계해야 한다.

## 7. 연동 시 확인할 사항

- 서버가 확장 출처의 요청을 허용하도록 필요한 경우 `CORS_ALLOWED_ORIGINS`에 `chrome-extension://<정확한 확장 ID>`를 추가한다. 워커의 host_permissions와 서버의 CORS 검사는 별개다. 현재 서버는 Authorization 헤더 노출을 설정하고 있다.
- `chrome://extensions`의 개발자 모드에서 압축 해제된 확장을 로드하고 발급된 ID를 확인한다.
- 로그인한 서비스 계정과 Gmail 계정이 다를 때 소유자가 서비스 계정으로 기록되는지 확인한다.
- 토큰 없이 생성·수정 요청이 거절되는지, 다른 회원의 trackingId로 수정할 수 없는지 확인한다.
- POST 201의 trackingId를 보관하고 PATCH 204는 JSON 파싱 없이 처리하는지 확인한다.
- 제목 255자 초과 시 저장 오류를 표시하고, 수정할 때 title/content를 모두 전달하는지 확인한다.
- 이미지 GET의 실제 이미지 반환·조회수 저장은 서버 구현 완료 후 확인한다. 현재 204를 이미지 반환 성공으로 간주하지 않는다.
- 팝업 닫힘·서비스 워커 재시작·브라우저 재시작·토큰 만료·로그아웃을 각각 처리한다.
- 작성창 두 개, 연속 클릭, 초안 재열기에서 잘못된 작성창 삽입과 중복 생성을 방지한다.
- Gmail 이미지 프록시·캐시·사전 로딩·이미지 차단 때문에 이미지 요청만으로 실제 열람 여부나 정확한 열람 횟수를 보장하지 않는다. UI에서는 측정 한계를 설명하고, 요청 IP를 수신자의 실제 IP로 단정하지 않는다.

이 문서 작성 과정에서 확장 프로그램이나 백엔드 기능을 구현하거나 빌드·테스트를 실행하지 않았다.
