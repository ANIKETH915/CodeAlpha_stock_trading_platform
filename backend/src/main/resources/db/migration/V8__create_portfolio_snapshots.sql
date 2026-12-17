CREATE TABLE portfolio_snapshots (
    trader_id UUID NOT NULL REFERENCES paper_accounts(trader_id),
    sample_bucket BIGINT NOT NULL,
    captured_at TIMESTAMP WITH TIME ZONE NOT NULL,
    cash_balance NUMERIC(30, 2) NOT NULL CHECK (cash_balance >= 0),
    holdings_value NUMERIC(30, 2) NOT NULL CHECK (holdings_value >= 0),
    cost_basis NUMERIC(30, 2) NOT NULL CHECK (cost_basis >= 0),
    PRIMARY KEY (trader_id, sample_bucket)
);
CREATE INDEX idx_portfolio_snapshots_time ON portfolio_snapshots (captured_at);
