ALTER TABLE gmail_messages
    ADD COLUMN thread_root_id UUID,
    ADD COLUMN reply_order INTEGER,
    ADD COLUMN direction VARCHAR(20) NOT NULL DEFAULT 'OUTGOING',
    ADD COLUMN message_id_header TEXT,
    ADD COLUMN in_reply_to_header TEXT,
    ADD COLUMN sent_at TIMESTAMP(6);

UPDATE gmail_messages
SET sent_at = created_at
WHERE sent_at IS NULL;

ALTER TABLE gmail_messages
    ADD CONSTRAINT fk_gmail_messages_thread_root
        FOREIGN KEY (thread_root_id) REFERENCES gmail_messages(id),
    ADD CONSTRAINT ck_gmail_messages_direction
        CHECK (direction IN ('INCOMING', 'OUTGOING')),
    ADD CONSTRAINT ck_gmail_messages_reply_order
        CHECK (
            (thread_root_id IS NULL AND reply_order IS NULL)
            OR
            (thread_root_id IS NOT NULL AND reply_order IS NOT NULL AND reply_order > 0)
        ),
    ADD CONSTRAINT uk_gmail_messages_member_google_message
        UNIQUE (member_id, google_message_id),
    ADD CONSTRAINT uk_gmail_messages_thread_reply_order
        UNIQUE (thread_root_id, reply_order);

CREATE INDEX idx_gmail_messages_thread_root_id
    ON gmail_messages (thread_root_id);

CREATE INDEX idx_gmail_messages_member_thread_sent_at
    ON gmail_messages (member_id, thread_id, sent_at);
