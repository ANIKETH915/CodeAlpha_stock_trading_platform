CREATE TABLE conditional_orders (
    trader_id UUID NOT NULL REFERENCES paper_accounts(trader_id),
    id UUID NOT NULL,
    symbol VARCHAR(16) NOT NULL REFERENCES stock_quotes(symbol),
    order_type VARCHAR(10) NOT NULL CHECK (order_type IN ('LIMIT_BUY', 'LIMIT_SELL', 'STOP_LOSS')),
    quantity INTEGER NOT NULL CHECK (quantity BETWEEN 1 AND 1000000),
    target_price NUMERIC(19, 2) NOT NULL CHECK (target_price > 0),
    status VARCHAR(9) NOT NULL CHECK (status IN ('PENDING', 'FILLED', 'REJECTED', 'CANCELLED')),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE,
    trade_id UUID UNIQUE REFERENCES paper_trades(id),
    execution_price NUMERIC(19, 2) CHECK (execution_price > 0),
    rejection_reason VARCHAR(160),
    PRIMARY KEY (trader_id, id),
    CHECK (
        (status = 'PENDING' AND completed_at IS NULL AND trade_id IS NULL
            AND execution_price IS NULL AND rejection_reason IS NULL)
        OR (status = 'FILLED' AND completed_at IS NOT NULL AND trade_id IS NOT NULL
            AND execution_price IS NOT NULL AND rejection_reason IS NULL)
        OR (status = 'REJECTED' AND completed_at IS NOT NULL AND trade_id IS NULL
            AND execution_price IS NULL AND rejection_reason IS NOT NULL)
        OR (status = 'CANCELLED' AND completed_at IS NOT NULL AND trade_id IS NULL
            AND execution_price IS NULL AND rejection_reason IS NULL)
    )
);
CREATE INDEX conditional_orders_pending_idx ON conditional_orders(status, created_at, trader_id, id);
CREATE INDEX conditional_orders_owner_idx ON conditional_orders(trader_id, created_at);
