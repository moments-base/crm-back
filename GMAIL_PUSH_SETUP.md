# Gmail Push Notification 설정

이 백엔드는 Gmail `users.watch`, Google Cloud Pub/Sub Push Subscription, Gmail
`users.history.list`를 사용해 새 답장을 동기화한다.

## 1. API 활성화

```bash
gcloud services enable gmail.googleapis.com pubsub.googleapis.com iamcredentials.googleapis.com
```

## 2. Topic 생성 및 Gmail 게시 권한 부여

```bash
gcloud pubsub topics create gmail-updates

gcloud pubsub topics add-iam-policy-binding gmail-updates \
  --member="serviceAccount:gmail-api-push@system.gserviceaccount.com" \
  --role="roles/pubsub.publisher"
```

Topic은 Gmail OAuth 클라이언트를 소유한 Google Cloud 프로젝트에 생성해야 한다.

## 3. Push 인증 서비스 계정 생성

```bash
gcloud iam service-accounts create pubsub-push \
  --display-name="Gmail Pub/Sub Push"
```

프로젝트 번호를 조회하고 Pub/Sub 서비스 에이전트에 OIDC 토큰 생성 권한을 부여한다.

```bash
gcloud projects describe <GCP_PROJECT_ID> --format="value(projectNumber)"

gcloud iam service-accounts add-iam-policy-binding \
  pubsub-push@<GCP_PROJECT_ID>.iam.gserviceaccount.com \
  --member="serviceAccount:service-<GCP_PROJECT_NUMBER>@gcp-sa-pubsub.iam.gserviceaccount.com" \
  --role="roles/iam.serviceAccountTokenCreator"
```

## 4. Push Subscription 생성

Webhook은 외부에서 접근할 수 있는 HTTPS 주소여야 한다.

```bash
gcloud pubsub subscriptions create gmail-updates-push \
  --topic=gmail-updates \
  --push-endpoint="https://<API_DOMAIN>/api/mail/google/push" \
  --push-auth-service-account="pubsub-push@<GCP_PROJECT_ID>.iam.gserviceaccount.com" \
  --push-auth-token-audience="https://<API_DOMAIN>/api/mail/google/push"
```

## 5. 백엔드 환경변수

```dotenv
GMAIL_PUSH_TOPIC_NAME=projects/<GCP_PROJECT_ID>/topics/gmail-updates
GMAIL_PUSH_AUDIENCE=https://<API_DOMAIN>/api/mail/google/push
GMAIL_PUSH_SERVICE_ACCOUNT_EMAIL=pubsub-push@<GCP_PROJECT_ID>.iam.gserviceaccount.com
GMAIL_PUSH_RENEW_CRON=0 0 3 * * *
```

`GMAIL_PUSH_TOPIC_NAME`이 비어 있으면 Push 기능은 비활성화된다. 활성화된 상태에서는
Gmail 연결 직후 Watch가 등록되며, 매일 만료가 하루 이내로 남은 Watch를 갱신한다.

기존에 연결된 Gmail 계정은 다음 Watch 갱신 스케줄 실행 시 등록된다. 즉시 등록하려면
계정을 다시 연결하거나 애플리케이션의 갱신 작업을 수동 실행한다.

## 6. 동작 확인

1. Gmail 계정을 연결한다.
2. `gmail_oauth_connections.gmail_history_id`와 `watch_expires_at`이 저장됐는지 확인한다.
3. 애플리케이션에서 보낸 메일에 외부 계정으로 답장한다.
4. Pub/Sub의 Push 요청 성공 수와 백엔드 로그를 확인한다.
5. `gmail_messages`에 `direction = 'INCOMING'`인 행이 생성됐는지 확인한다.
6. 메일 목록 API에서 해당 메시지의 `hasReply`가 `true`인지 확인한다.

Push 요청이 `2xx`가 아닌 응답을 받으면 Pub/Sub가 재전송하므로 동기화 로직은
`(member_id, google_message_id)` 유니크 제약조건을 이용해 중복 저장을 방지한다.
