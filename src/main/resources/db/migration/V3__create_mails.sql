CREATE TABLE mails (
    id UUID NOT NULL,
    title VARCHAR(255),
    content TEXT,
    member_id UUID NOT NULL,
    view_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_mails PRIMARY KEY (id)
);

CREATE INDEX idx_mails_member_id ON mails (member_id);
