DROP INDEX IF EXISTS idx_gmail_oauth_connections_watch_expires_at;

ALTER TABLE gmail_oauth_connections
    DROP COLUMN IF EXISTS gmail_history_id,
    DROP COLUMN IF EXISTS watch_expires_at;
