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
    CONSTRAINT pk_members PRIMARY KEY (id),
    CONSTRAINT uk_members_email UNIQUE (email)
);

CREATE TABLE teams (
    id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_teams PRIMARY KEY (id)
);

CREATE TABLE team_members (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    team_id UUID NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_team_members PRIMARY KEY (id)
);

CREATE TABLE customers (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    affiliation VARCHAR(255),
    email VARCHAR(255),
    phone_number VARCHAR(255),
    summary TEXT,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_customers PRIMARY KEY (id)
);

CREATE TABLE refresh_tokens (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    token VARCHAR(512) NOT NULL,
    expiry_date TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_member UNIQUE (member_id),
    CONSTRAINT uk_refresh_tokens_token UNIQUE (token)
);

CREATE INDEX idx_team_members_member_id ON team_members (member_id);
CREATE INDEX idx_team_members_team_id ON team_members (team_id);
CREATE INDEX idx_customers_team_id ON customers (team_id);