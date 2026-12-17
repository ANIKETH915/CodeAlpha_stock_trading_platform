package com.tradeflow.dto;

import java.util.List;

public record PriceHistoryResponse(
        String symbol,
        String currency,
        String marketDataMode,
        List<PricePoint> points
) {
}
