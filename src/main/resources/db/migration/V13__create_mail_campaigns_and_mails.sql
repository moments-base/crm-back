CREATE TABLE mail_campaigns (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    cc JSONB NOT NULL,
    bcc JSONB NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_mail_campaigns PRIMARY KEY (id)
);

CREATE INDEX idx_mail_campaigns_member_id ON mail_campaigns (member_id);

CREATE TABLE mails (
    id VARCHAR(255) NOT NULL,
    campaign_id UUID NOT NULL,
    to_address VARCHAR(320) NOT NULL,
    view_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_mails PRIMARY KEY (id),
    CONSTRAINT fk_mails_campaign FOREIGN KEY (campaign_id) REFERENCES mail_campaigns (id)
);

CREATE INDEX idx_mails_campaign_id ON mails (campaign_id);
