CREATE TABLE traders (
    id UUID PRIMARY KEY,
    display_name VARCHAR(80) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL
);

CREATE TABLE paper_accounts (
    trader_id UUID PRIMARY KEY REFERENCES traders(id),
    cash_balance NUMERIC(19, 2) NOT NULL CHECK (cash_balance >= 0),
    version BIGINT NOT NULL
);
