ALTER TABLE team_usage_passes
    ADD COLUMN usable_from TIMESTAMP(6);

UPDATE team_usage_passes
SET usable_from = COALESCE(created_at, CURRENT_TIMESTAMP)
WHERE usable_from IS NULL;

ALTER TABLE team_usage_passes
    ALTER COLUMN usable_from SET NOT NULL;
