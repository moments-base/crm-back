ALTER TABLE calenders
    DROP COLUMN ai_summary,
    DROP COLUMN ai_objectives,
    DROP COLUMN ai_customer_status,
    ADD COLUMN result TEXT;
