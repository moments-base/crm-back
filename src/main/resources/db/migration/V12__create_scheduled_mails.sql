CREATE TABLE scheduled_mails (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    to_recipients JSONB NOT NULL,
    cc_recipients JSONB NOT NULL,
    bcc_recipients JSONB NOT NULL,
    subject VARCHAR(255) NOT NULL,
    body_html TEXT NOT NULL,
    scheduled_at TIMESTAMP(6) NOT NULL,
    status VARCHAR(20) NOT NULL,
    sent_at TIMESTAMP(6),
    failure_message VARCHAR(2000),
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_scheduled_mails PRIMARY KEY (id)
);

CREATE INDEX idx_scheduled_mails_status_scheduled_at
    ON scheduled_mails (status, scheduled_at);
