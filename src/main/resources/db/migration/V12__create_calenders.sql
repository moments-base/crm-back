CREATE TABLE calenders (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    customer_id UUID,
    time TIMESTAMP(6) NOT NULL,
    end_time TIMESTAMP(6),
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    ai_summary TEXT,
    ai_objectives TEXT,
    ai_customer_status TEXT,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_calenders PRIMARY KEY (id)
);

CREATE INDEX idx_calenders_team_id ON calenders (team_id);
CREATE INDEX idx_calenders_customer_id ON calenders (customer_id);
CREATE INDEX idx_calenders_time ON calenders (time);
