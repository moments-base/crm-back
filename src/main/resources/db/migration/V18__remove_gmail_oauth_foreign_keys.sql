ALTER TABLE gmail_oauth_connections
    DROP CONSTRAINT IF EXISTS fk_gmail_oauth_connections_member;

ALTER TABLE gmail_oauth_states
    DROP CONSTRAINT IF EXISTS fk_gmail_oauth_states_member;

ALTER TABLE gmail_oauth_states
    ALTER COLUMN state_hash TYPE VARCHAR(64);
