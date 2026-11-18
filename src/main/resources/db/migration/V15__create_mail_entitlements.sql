CREATE TABLE mail_entitlements (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    starts_at TIMESTAMP(6) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    daily_send_limit INTEGER NOT NULL DEFAULT 30,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_mail_entitlements PRIMARY KEY (id),
    CONSTRAINT uk_mail_entitlements_member_id UNIQUE (member_id),
    CONSTRAINT fk_mail_entitlements_member FOREIGN KEY (member_id) REFERENCES members (id),
    CONSTRAINT ck_mail_entitlements_period CHECK (starts_at < expires_at),
    CONSTRAINT ck_mail_entitlements_daily_limit CHECK (daily_send_limit > 0)
);

INSERT INTO mail_entitlements (
    id, member_id, starts_at, expires_at, daily_send_limit, created_at, updated_at, deleted
)
SELECT gen_random_uuid(), id, LOCALTIMESTAMP, LOCALTIMESTAMP + INTERVAL '30 days',
       30, LOCALTIMESTAMP, LOCALTIMESTAMP, FALSE
FROM members
WHERE deleted = FALSE;
