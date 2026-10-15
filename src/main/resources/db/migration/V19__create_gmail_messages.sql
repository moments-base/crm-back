CREATE TABLE gmail_messages (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    google_message_id VARCHAR(255) NOT NULL,
    thread_id VARCHAR(255),
    sender_email VARCHAR(320) NOT NULL,
    to_recipients TEXT NOT NULL,
    cc_recipients TEXT NOT NULL,
    bcc_recipients TEXT NOT NULL,
    subject TEXT NOT NULL,
    body TEXT NOT NULL,
    html BOOLEAN NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_gmail_messages PRIMARY KEY (id)
);

CREATE INDEX idx_gmail_messages_member_id
    ON gmail_messages (member_id);

CREATE INDEX idx_gmail_messages_google_message_id
    ON gmail_messages (google_message_id);

CREATE TABLE gmail_message_open_events (
    message_id UUID NOT NULL,
    opened_order INTEGER NOT NULL,
    opened_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_gmail_message_open_events PRIMARY KEY (message_id, opened_order)
);
