CREATE TABLE stock_quotes (
    symbol VARCHAR(16) PRIMARY KEY,
    company_name VARCHAR(120) NOT NULL,
    price NUMERIC(19, 2) NOT NULL CHECK (price > 0),
    last_change_percent NUMERIC(9, 4) NOT NULL CHECK (last_change_percent > -100),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
