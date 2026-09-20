CREATE TABLE customer_funnels (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    customer_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    target_date DATE,
    priority VARCHAR(255) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(255) NOT NULL DEFAULT 'POTENTIAL',
    summary TEXT,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_customer_funnels PRIMARY KEY (id)
);

CREATE TABLE customer_funnel_memos (
    id UUID NOT NULL,
    customer_funnel_id UUID NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_customer_funnel_memos PRIMARY KEY (id)
);

CREATE INDEX idx_customer_funnels_team_id ON customer_funnels (team_id);
CREATE INDEX idx_customer_funnels_customer_id ON customer_funnels (customer_id);
CREATE INDEX idx_customer_funnels_status ON customer_funnels (status);
CREATE INDEX idx_customer_funnel_memos_customer_funnel_id ON customer_funnel_memos (customer_funnel_id);
