CREATE TABLE contact_keys (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    key_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMP(6),
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_contact_keys PRIMARY KEY (id),
    CONSTRAINT uk_contact_keys_key_hash UNIQUE (key_hash)
);

CREATE INDEX idx_contact_keys_member_id
    ON contact_keys (member_id);
