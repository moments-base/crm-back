CREATE TABLE gmail_bulk_messages (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    team_member_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_gmail_bulk_messages PRIMARY KEY (id),
    CONSTRAINT fk_gmail_bulk_messages_team
        FOREIGN KEY (team_id) REFERENCES teams(id),
    CONSTRAINT fk_gmail_bulk_messages_team_member
        FOREIGN KEY (team_member_id) REFERENCES team_members(id)
);

ALTER TABLE gmail_messages
    ADD COLUMN bulk_message_id UUID,
    ADD CONSTRAINT fk_gmail_messages_bulk_message
        FOREIGN KEY (bulk_message_id) REFERENCES gmail_bulk_messages(id);

CREATE INDEX idx_gmail_bulk_messages_team_member_created_at
    ON gmail_bulk_messages (team_member_id, created_at);

CREATE INDEX idx_gmail_messages_bulk_message_id
    ON gmail_messages (bulk_message_id);
