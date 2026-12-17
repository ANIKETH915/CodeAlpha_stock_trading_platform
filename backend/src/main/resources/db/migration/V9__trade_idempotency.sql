ALTER TABLE paper_trades ADD COLUMN request_key UUID;
ALTER TABLE paper_trades ADD COLUMN resulting_cash NUMERIC(19, 2);
ALTER TABLE paper_trades ADD CONSTRAINT uq_trade_request UNIQUE (trader_id, request_key);
ALTER TABLE paper_trades ADD CONSTRAINT ck_trade_receipt CHECK (
    (request_key IS NULL AND resulting_cash IS NULL)
    OR (request_key IS NOT NULL AND resulting_cash IS NOT NULL AND resulting_cash >= 0)
);
CREATE INDEX idx_paper_trades_trader_symbol ON paper_trades (trader_id, symbol);
