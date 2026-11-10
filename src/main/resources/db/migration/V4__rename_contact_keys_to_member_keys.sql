ALTER TABLE contact_keys RENAME TO member_keys;

ALTER TABLE member_keys
    RENAME CONSTRAINT pk_contact_keys TO pk_member_keys;

ALTER TABLE member_keys
    RENAME CONSTRAINT uk_contact_keys_key_hash TO uk_member_keys_key_hash;

ALTER INDEX idx_contact_keys_member_id RENAME TO idx_member_keys_member_id;
