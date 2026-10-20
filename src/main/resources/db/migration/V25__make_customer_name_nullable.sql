ALTER TABLE customers
    ALTER COLUMN name DROP NOT NULL;

UPDATE customers
SET name = NULL
WHERE funnel_status = 'TEMPORARY'
  AND name = '임시고객';
