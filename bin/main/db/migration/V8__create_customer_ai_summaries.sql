CREATE TABLE customer_ai_summaries (
    id UUID NOT NULL,
    customer_id UUID NOT NULL,
    summary TEXT NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_customer_ai_summaries PRIMARY KEY (id)
);

CREATE INDEX idx_customer_ai_summaries_customer_id ON customer_ai_summaries (customer_id);
