-- Scope Gmail OAuth connections and messages to teams and team members.
ALTER TABLE gmail_oauth_connections
    ADD COLUMN team_id UUID,
    ADD COLUMN team_member_id UUID;

WITH memberships AS (
    SELECT DISTINCT ON (team_member.member_id)
           team_member.member_id,
           team_member.id,
           team_member.team_id
    FROM team_members team_member
    WHERE team_member.deleted = FALSE
    ORDER BY
        team_member.member_id,
        team_member.created_at ASC NULLS LAST,
        team_member.id ASC
)
UPDATE gmail_oauth_connections connection
SET team_member_id = membership.id,
    team_id = membership.team_id
FROM memberships membership
WHERE membership.member_id = connection.member_id;

ALTER TABLE gmail_oauth_connections
    ALTER COLUMN team_id SET NOT NULL,
    ALTER COLUMN team_member_id SET NOT NULL;

DROP INDEX IF EXISTS uk_gmail_oauth_connections_member_active;

ALTER TABLE gmail_oauth_connections
    DROP COLUMN member_id;

CREATE UNIQUE INDEX uk_gmail_oauth_connections_team_member_active
    ON gmail_oauth_connections (team_member_id)
    WHERE deleted = FALSE;

CREATE INDEX idx_gmail_oauth_connections_team_id
    ON gmail_oauth_connections (team_id);

ALTER TABLE gmail_messages
    ADD COLUMN team_id UUID,
    ADD COLUMN team_member_id UUID;

WITH memberships AS (
    SELECT DISTINCT ON (team_member.member_id)
           team_member.member_id,
           team_member.id,
           team_member.team_id
    FROM team_members team_member
    WHERE team_member.deleted = FALSE
    ORDER BY
        team_member.member_id,
        team_member.created_at ASC NULLS LAST,
        team_member.id ASC
)
UPDATE gmail_messages message
SET team_member_id = membership.id,
    team_id = membership.team_id
FROM memberships membership
WHERE membership.member_id = message.member_id;

ALTER TABLE gmail_messages
    ALTER COLUMN team_id SET NOT NULL,
    ALTER COLUMN team_member_id SET NOT NULL;

ALTER TABLE gmail_messages
    DROP CONSTRAINT IF EXISTS uk_gmail_messages_member_google_message;

DROP INDEX IF EXISTS idx_gmail_messages_member_id;
DROP INDEX IF EXISTS idx_gmail_messages_member_thread_sent_at;

ALTER TABLE gmail_messages
    DROP COLUMN member_id,
    ADD CONSTRAINT uk_gmail_messages_team_member_google_message
        UNIQUE (team_member_id, google_message_id);

CREATE INDEX idx_gmail_messages_team_id
    ON gmail_messages (team_id);

CREATE INDEX idx_gmail_messages_team_member_thread_sent_at
    ON gmail_messages (team_member_id, thread_id, sent_at);
