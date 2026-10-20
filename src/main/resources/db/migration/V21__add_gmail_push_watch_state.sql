ALTER TABLE gmail_oauth_connections
    ADD COLUMN gmail_history_id VARCHAR(255),
    ADD COLUMN watch_expires_at TIMESTAMP(6);

CREATE INDEX idx_gmail_oauth_connections_google_email_active
    ON gmail_oauth_connections (LOWER(google_email))
    WHERE deleted = FALSE;

CREATE INDEX idx_gmail_oauth_connections_watch_expires_at
    ON gmail_oauth_connections (watch_expires_at)
    WHERE deleted = FALSE;
