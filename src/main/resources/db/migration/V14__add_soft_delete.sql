ALTER TABLE members ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE teams ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE team_members ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE customers ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE refresh_tokens ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE customer_memos ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE customer_funnels ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE customer_funnel_memos ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE customer_ai_summaries ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE calenders ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;

-- Soft-deleted rows must not block reuse of values that are unique among active rows.
ALTER TABLE members DROP CONSTRAINT uk_members_email;
CREATE UNIQUE INDEX uk_members_email_active ON members (email) WHERE deleted = FALSE;

ALTER TABLE refresh_tokens DROP CONSTRAINT uk_refresh_tokens_member;
ALTER TABLE refresh_tokens DROP CONSTRAINT uk_refresh_tokens_token;
CREATE UNIQUE INDEX uk_refresh_tokens_member_active ON refresh_tokens (member_id) WHERE deleted = FALSE;
CREATE UNIQUE INDEX uk_refresh_tokens_token_active ON refresh_tokens (token) WHERE deleted = FALSE;
