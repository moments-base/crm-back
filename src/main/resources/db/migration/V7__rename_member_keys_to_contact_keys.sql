ALTER TABLE member_keys RENAME TO contact_keys;

ALTER TABLE contact_keys DROP COLUMN expires_at;

ALTER TABLE contact_keys
    RENAME CONSTRAINT pk_member_keys TO pk_contact_keys;

ALTER TABLE contact_keys
    RENAME CONSTRAINT uk_member_keys_key TO uk_contact_keys_key;

ALTER INDEX idx_member_keys_member_id RENAME TO idx_contact_keys_member_id;
