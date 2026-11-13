CREATE TABLE member_entitlements (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    contact_storage_limit INTEGER NOT NULL,
    ai_usage_limit BIGINT NOT NULL,
    expires_at TIMESTAMP(6),
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_member_entitlements PRIMARY KEY (id),
    CONSTRAINT uk_member_entitlements_member_id UNIQUE (member_id)
);
