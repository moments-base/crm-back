CREATE TABLE contacts (
      id UUID NOT NULL,
      name VARCHAR(100) NOT NULL,
      email VARCHAR(320) NOT NULL,
      type VARCHAR(30) NOT NULL,
      content TEXT NOT NULL,
      created_at TIMESTAMP(6),
      updated_at TIMESTAMP(6),
      deleted BOOLEAN NOT NULL DEFAULT FALSE,
      CONSTRAINT pk_contacts PRIMARY KEY (id)
);

CREATE INDEX idx_contacts_created_at ON contacts (created_at DESC);