CREATE TABLE members (
    id UUID NOT NULL,
    email VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    picture VARCHAR(255),
    provider VARCHAR(255) NOT NULL,
    provider_id VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_members PRIMARY KEY (id),
    CONSTRAINT uk_members_email UNIQUE (email)
);

CREATE TABLE teams (
    id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_teams PRIMARY KEY (id)
);

CREATE TABLE team_members (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    team_id UUID NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_team_members PRIMARY KEY (id)
);

CREATE TABLE refresh_tokens (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    token VARCHAR(512) NOT NULL,
    expiry_date TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_token UNIQUE (token)
);

CREATE TABLE team_usage_passes (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    plan VARCHAR(20) NOT NULL,
    usable_until TIMESTAMP(6),
    usable_from TIMESTAMP(6) NOT NULL,
    trial BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_team_usage_passes PRIMARY KEY (id),
    CONSTRAINT uk_team_usage_passes_team_id UNIQUE (team_id)
);

CREATE TABLE contacts (
    id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(320) NOT NULL,
    type VARCHAR(30) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_contacts PRIMARY KEY (id)
);

CREATE INDEX idx_members_provider_provider_id
    ON members (provider, provider_id);

CREATE INDEX idx_team_members_member_id
    ON team_members (member_id);

CREATE INDEX idx_team_members_team_member_id
    ON team_members (team_id, member_id);

CREATE INDEX idx_contacts_created_at
    ON contacts (created_at DESC);
