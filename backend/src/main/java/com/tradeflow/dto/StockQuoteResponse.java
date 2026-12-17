package com.tradeflow.dto;

import com.tradeflow.entity.StockQuote;

import java.math.BigDecimal;
import java.time.Instant;

public record StockQuoteResponse(
        String symbol,
        String companyName,
        BigDecimal price,
        BigDecimal lastChangePercent,
        String currency,
        String marketDataMode,
        Instant updatedAt
) {
    public static StockQuoteResponse from(StockQuote quote) {
        return new StockQuoteResponse(
                quote.getSymbol(), quote.getCompanyName(), quote.getPrice(),
                quote.getLastChangePercent(), "INR", "SIMULATED", quote.getUpdatedAt()
        );
    }
}
