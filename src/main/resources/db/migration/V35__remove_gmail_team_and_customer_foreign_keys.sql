
ALTER TABLE gmail_messages
    DROP CONSTRAINT IF EXISTS fk_gmail_messages_customer,
    DROP CONSTRAINT IF EXISTS fk_gmail_messages_bulk_message;

ALTER TABLE gmail_bulk_messages
    DROP CONSTRAINT IF EXISTS fk_gmail_bulk_messages_team,
    DROP CONSTRAINT IF EXISTS fk_gmail_bulk_messages_team_member;
