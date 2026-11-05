CREATE TABLE contacts (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    source VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    external_id VARCHAR(255),
    customer JSONB,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    raw_data JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_contacts PRIMARY KEY (id)
);
