# Gmail OAuth 연동 설정

Gmail OAuth는 프론트엔드가 Google 인증 화면을 열고, Google이 프론트 callback으로 전달한 `code`와 `state`를 백엔드에 전달하는 구조입니다. Google access/refresh token은 프론트에 노출하지 않고 백엔드에서만 교환·저장합니다.

## 1. Google Cloud Console

1. Gmail API를 활성화합니다.
2. OAuth 동의 화면에 아래 scope를 등록합니다.
   - `openid`
   - `https://www.googleapis.com/auth/userinfo.email`
   - `https://www.googleapis.com/auth/gmail.send`
   - `https://www.googleapis.com/auth/gmail.readonly`
3. Web application OAuth Client의 승인된 리디렉션 URI에 프론트 callback을 등록합니다.
   - 로컬 예시: `http://localhost:3000/oauth/gmail/callback`
   - 운영 예시: `https://app.example.com/oauth/gmail/callback`

## 2. 백엔드 환경 변수

```dotenv
GMAIL_OAUTH_CLIENT_ID=<GOOGLE_OAUTH_CLIENT_ID>
GMAIL_OAUTH_CLIENT_SECRET=<GOOGLE_OAUTH_CLIENT_SECRET>
GMAIL_OAUTH_REDIRECT_URI=http://localhost:3000/oauth/gmail/callback
GMAIL_TOKEN_ENCRYPTION_KEY=<32자 이상의 별도 랜덤 비밀키>
```

`GMAIL_OAUTH_REDIRECT_URI`는 프론트가 Google 인증 요청에 사용한 redirect URI 및 Google Cloud Console 등록값과 완전히 같아야 합니다.

`GMAIL_OAUTH_CLIENT_ID`와 `GMAIL_OAUTH_CLIENT_SECRET`을 생략하면 기존 Google 로그인용 값을 사용합니다. 토큰 암호화 키도 설정하지 않으면 기존 JWT secret을 사용하지만, 운영 환경에서는 키 분리를 권장합니다.

선택 설정:

```dotenv
GMAIL_OAUTH_SCOPES=openid,https://www.googleapis.com/auth/userinfo.email,https://www.googleapis.com/auth/gmail.send,https://www.googleapis.com/auth/gmail.readonly
GMAIL_OAUTH_STATE_TTL_SECONDS=600
```

## 3. 프론트 연동 순서

백엔드 API 요청에는 CRM JWT를 `Authorization: Bearer <token>`으로 보냅니다.

1. 프론트가 `GET /api/mail/google/oauth/authorization-url`을 호출합니다.
2. 응답의 `authorizationUrl`로 현재 창 또는 popup을 이동합니다.
3. Google 인증 후 프론트 callback이 URL query의 `code`와 `state`를 받습니다.
4. 프론트가 두 값을 `POST /api/mail/google/oauth/connect`로 전달합니다.
5. 백엔드는 JWT 사용자와 일회성 state 소유자가 같은지 검증하고 Google token을 교환·저장합니다.

연결 요청 예시:

```http
POST /api/mail/google/oauth/connect
Authorization: Bearer <CRM_ACCESS_TOKEN>
Content-Type: application/json

{
  "code": "4/0A...",
  "state": "백엔드가 authorizationUrl에 포함한 state"
}
```

프론트 callback 처리 예시:

```javascript
const params = new URLSearchParams(window.location.search);

await fetch(`${API_BASE_URL}/api/mail/google/oauth/connect`, {
  method: "POST",
  headers: {
    Authorization: `Bearer ${crmAccessToken}`,
    "Content-Type": "application/json",
  },
  body: JSON.stringify({
    code: params.get("code"),
    state: params.get("state"),
  }),
});
```

## 4. 연결 이후 API

- `GET /api/mail/google/oauth/connection`: 연결 상태 조회
- `DELETE /api/mail/google/oauth/connection`: Google token 폐기 및 연결 해제
- `POST /api/mail/google/messages/send`: 연결된 Gmail로 메일 발송
- `GET /api/mail/google/messages/{messageId}/replies`: 발송 메일에 도착한 답장 본문 조회
- `GET /api/mail/google/messages/{messageId}/conversation`: 원본과 수신/발신 답장을 시간순으로 조회
- `POST /api/mail/google/messages/{messageId}/replies`: 같은 Gmail 스레드에 답장 발송

`gmail.readonly` 권한을 추가하기 전에 연결했던 사용자는 Gmail 계정을 다시 연결해야 답장을 조회할 수 있습니다.

발송 요청 예시:

```json
{
  "to": ["customer@example.com"],
  "cc": [],
  "bcc": [],
  "subject": "미팅 안내",
  "body": "<p>내일 오후 2시에 뵙겠습니다.</p>",
  "html": true
}
```

답장 발송 요청 예시:

```json
{
  "body": "확인했습니다. 다음 일정으로 진행하겠습니다.",
  "html": false,
  "replyAll": true
}
```

`replyAll`이 `false`이면 가장 최근 수신 메일의 `Reply-To` 또는 `From` 주소에만
답장합니다. `true`이면 해당 메일의 `To`, `Cc` 수신자도 포함하되 연결된 Gmail
계정 주소는 제외합니다.

## 5. 대화 메시지 저장

원본 메일과 이후의 수신·발신 답장은 모두 `gmail_messages`에 저장됩니다.
답장은 `thread_root_id`로 최초 메시지를 자기참조하고 `reply_order`로 순서를
가집니다. 최초 메시지는 두 값이 모두 `NULL`이며 전체 대화는 Gmail의 `thread_id`로
묶습니다. 실제 이메일 응답 관계는 `in_reply_to_header`에 별도로 보존합니다.

- 최초 메일 발송 성공 시 `OUTGOING` 메시지를 즉시 저장합니다.
- 답장 발송 성공 시 후속 `OUTGOING` 메시지를 즉시 저장합니다.
- 답장 또는 전체 대화 조회 시 Gmail 스레드의 모든 메시지를 동기화합니다.
- `(member_id, google_message_id)` 고유 제약으로 같은 메시지의 중복 저장을 막습니다.
- 기존 데이터는 부모가 없는 `OUTGOING` 대화 루트로 유지됩니다.

OAuth access/refresh token은 AES-256-GCM으로 암호화해 `gmail_oauth_connections`에 저장합니다. OAuth state는 원문이 아닌 SHA-256 hash로 저장하고 한 번 사용하거나 만료되면 폐기합니다.
