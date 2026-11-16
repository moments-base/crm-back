CREATE TABLE gmail_credentials (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    access_token TEXT NOT NULL,
    refresh_token TEXT,
    scope TEXT NOT NULL,
    token_type VARCHAR(30) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_gmail_credentials PRIMARY KEY (id),
    CONSTRAINT uk_gmail_credentials_member_id UNIQUE (member_id)
);
