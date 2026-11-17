ALTER TABLE mails ADD COLUMN tracking_id UUID;

UPDATE mails SET tracking_id = gen_random_uuid() WHERE tracking_id IS NULL;

ALTER TABLE mails ALTER COLUMN tracking_id SET NOT NULL;

CREATE UNIQUE INDEX uq_mails_tracking_id ON mails (tracking_id);
