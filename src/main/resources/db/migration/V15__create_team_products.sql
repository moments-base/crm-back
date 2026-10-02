CREATE TABLE team_products (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    summary TEXT NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_team_products PRIMARY KEY (id)
);

CREATE INDEX idx_team_products_team_id ON team_products (team_id);
