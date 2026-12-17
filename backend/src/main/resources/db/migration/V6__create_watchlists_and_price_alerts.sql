CREATE TABLE watchlist_items (
    trader_id UUID NOT NULL REFERENCES traders(id) ON DELETE CASCADE,
    symbol VARCHAR(16) NOT NULL REFERENCES stock_quotes(symbol),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (trader_id, symbol)
);

CREATE TABLE price_alerts (
    id UUID PRIMARY KEY,
    trader_id UUID NOT NULL REFERENCES traders(id) ON DELETE CASCADE,
    symbol VARCHAR(16) NOT NULL REFERENCES stock_quotes(symbol),
    direction VARCHAR(5) NOT NULL CHECK (direction IN ('ABOVE', 'BELOW')),
    target_price NUMERIC(19, 2) NOT NULL CHECK (target_price > 0),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    triggered_at TIMESTAMP WITH TIME ZONE,
    triggered_price NUMERIC(19, 2) CHECK (triggered_price > 0),
    acknowledged_at TIMESTAMP WITH TIME ZONE,
    UNIQUE (trader_id, symbol, direction, target_price),
    CHECK ((triggered_at IS NULL AND triggered_price IS NULL)
        OR (triggered_at IS NOT NULL AND triggered_price IS NOT NULL)),
    CHECK (acknowledged_at IS NULL OR triggered_at IS NOT NULL)
);

CREATE INDEX price_alerts_owner_idx ON price_alerts(trader_id, created_at);
CREATE INDEX price_alerts_evaluation_idx ON price_alerts(symbol, triggered_at);
