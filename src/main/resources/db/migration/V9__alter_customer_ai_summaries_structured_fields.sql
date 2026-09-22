ALTER TABLE customer_ai_summaries
    ADD COLUMN key_needs TEXT,
    ADD COLUMN progress TEXT,
    ADD COLUMN next_action TEXT;

UPDATE customer_ai_summaries
SET key_needs = COALESCE(summary, ''),
    progress = '',
    next_action = ''
WHERE key_needs IS NULL;

ALTER TABLE customer_ai_summaries
    ALTER COLUMN key_needs SET NOT NULL,
    ALTER COLUMN progress SET NOT NULL,
    ALTER COLUMN next_action SET NOT NULL,
    DROP COLUMN summary;
