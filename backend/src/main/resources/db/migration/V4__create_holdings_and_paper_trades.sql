CREATE TABLE holdings (
    id UUID PRIMARY KEY,
    trader_id UUID NOT NULL REFERENCES paper_accounts(trader_id),
    symbol VARCHAR(16) NOT NULL REFERENCES stock_quotes(symbol),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    cost_basis NUMERIC(19, 2) NOT NULL CHECK (cost_basis >= 0),
    CONSTRAINT uq_holdings_trader_symbol UNIQUE (trader_id, symbol)
);

CREATE TABLE paper_trades (
    id UUID PRIMARY KEY,
    trader_id UUID NOT NULL REFERENCES paper_accounts(trader_id),
    symbol VARCHAR(16) NOT NULL REFERENCES stock_quotes(symbol),
    side VARCHAR(4) NOT NULL CHECK (side IN ('BUY', 'SELL')),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(19, 2) NOT NULL CHECK (unit_price > 0),
    total_amount NUMERIC(19, 2) NOT NULL CHECK (total_amount > 0 AND total_amount = quantity * unit_price),
    realized_pnl NUMERIC(19, 2) NOT NULL,
    executed_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_paper_trades_trader_time ON paper_trades (trader_id, executed_at, id);
