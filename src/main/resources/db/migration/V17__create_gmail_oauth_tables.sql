CREATE TABLE gmail_oauth_connections (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    google_email VARCHAR(320) NOT NULL,
    access_token_encrypted TEXT NOT NULL,
    refresh_token_encrypted TEXT NOT NULL,
    access_token_expires_at TIMESTAMP(6) NOT NULL,
    granted_scopes TEXT,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_gmail_oauth_connections PRIMARY KEY (id),
    CONSTRAINT fk_gmail_oauth_connections_member
        FOREIGN KEY (member_id) REFERENCES members (id)
);

CREATE UNIQUE INDEX uk_gmail_oauth_connections_member_active
    ON gmail_oauth_connections (member_id)
    WHERE deleted = FALSE;

CREATE TABLE gmail_oauth_states (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    state_hash CHAR(64) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_gmail_oauth_states PRIMARY KEY (id),
    CONSTRAINT uk_gmail_oauth_states_hash UNIQUE (state_hash),
    CONSTRAINT fk_gmail_oauth_states_member
        FOREIGN KEY (member_id) REFERENCES members (id) ON DELETE CASCADE
);

CREATE INDEX idx_gmail_oauth_states_expires_at
    ON gmail_oauth_states (expires_at);
