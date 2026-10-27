CREATE TABLE team_usage_passes (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    usable_until TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_team_usage_passes PRIMARY KEY (id),
    CONSTRAINT uk_team_usage_passes_team_id UNIQUE (team_id)
);
