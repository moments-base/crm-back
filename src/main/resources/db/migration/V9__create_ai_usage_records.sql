CREATE TABLE ai_usage_records (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    response_id VARCHAR(255) NOT NULL,
    model VARCHAR(100) NOT NULL,
    input_tokens BIGINT NOT NULL,
    cached_input_tokens BIGINT NOT NULL,
    cache_write_tokens BIGINT NOT NULL,
    output_tokens BIGINT NOT NULL,
    reasoning_tokens BIGINT NOT NULL,
    total_tokens BIGINT NOT NULL,
    cost_usd NUMERIC(18, 10) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_ai_usage_records PRIMARY KEY (id),
    CONSTRAINT uk_ai_usage_records_response_id UNIQUE (response_id)
);

CREATE INDEX idx_ai_usage_records_member_id_created_at
    ON ai_usage_records (member_id, created_at DESC);
