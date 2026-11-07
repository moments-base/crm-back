ALTER TABLE member_keys RENAME COLUMN key_hash TO key;

ALTER TABLE member_keys
    ALTER COLUMN key TYPE VARCHAR(255);

ALTER TABLE member_keys
    RENAME CONSTRAINT uk_member_keys_key_hash TO uk_member_keys_key;
