ALTER TABLE sales
    ADD COLUMN title VARCHAR(255),
    ADD COLUMN amount NUMERIC(19, 2),
    ADD COLUMN currency VARCHAR(3),
    ADD COLUMN deadline DATE,
    ADD COLUMN priority VARCHAR(255);

UPDATE sales
SET title = '제목 없음',
    amount = 0,
    currency = 'KRW',
    deadline = CURRENT_DATE,
    priority = 'MEDIUM'
WHERE title IS NULL
   OR amount IS NULL
   OR currency IS NULL
   OR deadline IS NULL
   OR priority IS NULL;

ALTER TABLE sales
    ALTER COLUMN title SET NOT NULL,
    ALTER COLUMN amount SET NOT NULL,
    ALTER COLUMN currency SET DEFAULT 'KRW',
    ALTER COLUMN currency SET NOT NULL,
    ALTER COLUMN deadline SET NOT NULL,
    ALTER COLUMN priority SET DEFAULT 'MEDIUM',
    ALTER COLUMN priority SET NOT NULL,
    ADD CONSTRAINT ck_sales_amount_non_negative CHECK (amount >= 0);
