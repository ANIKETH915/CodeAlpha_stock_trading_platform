CREATE TABLE market_price_history (
    symbol VARCHAR(16) NOT NULL REFERENCES stock_quotes(symbol),
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,
    price NUMERIC(19, 2) NOT NULL CHECK (price > 0),
    PRIMARY KEY (symbol, recorded_at)
);

CREATE INDEX market_price_history_recorded_at_idx
    ON market_price_history(recorded_at);

-- Preserve the existing observed quote; never backfill fabricated history.
INSERT INTO market_price_history (symbol, recorded_at, price)
SELECT symbol, updated_at, price FROM stock_quotes;
