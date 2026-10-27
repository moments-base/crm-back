ALTER TABLE gmail_messages
    ADD COLUMN customer_id UUID;

UPDATE gmail_messages message
SET customer_id = (
    SELECT customer.id
    FROM customers customer
    WHERE customer.team_id = message.team_id
      AND customer.deleted = FALSE
      AND LOWER(customer.email) = LOWER(message.sender_email)
    ORDER BY customer.created_at ASC
    LIMIT 1
)
WHERE message.direction = 'INCOMING'
  AND EXISTS (
      SELECT 1
      FROM customers customer
      WHERE customer.team_id = message.team_id
        AND customer.deleted = FALSE
        AND LOWER(customer.email) = LOWER(message.sender_email)
  );

ALTER TABLE gmail_messages
    ADD CONSTRAINT fk_gmail_messages_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id);

CREATE INDEX idx_gmail_messages_customer_id
    ON gmail_messages (customer_id);
