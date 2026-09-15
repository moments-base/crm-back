CREATE TABLE sales (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    customer_id UUID NOT NULL,
    status VARCHAR(255) NOT NULL,
    summary TEXT,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_sales PRIMARY KEY (id)
);

CREATE TABLE customer_memos (
    id UUID NOT NULL,
    customer_id UUID NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_customer_memos PRIMARY KEY (id)
);

CREATE TABLE sale_memos (
    id UUID NOT NULL,
    sale_id UUID NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_sale_memos PRIMARY KEY (id)
);

CREATE INDEX idx_sales_team_id ON sales (team_id);
CREATE INDEX idx_sales_customer_id ON sales (customer_id);
CREATE INDEX idx_customer_memos_customer_id ON customer_memos (customer_id);
CREATE INDEX idx_sale_memos_sale_id ON sale_memos (sale_id);