package com.tradeflow.dto;

import com.tradeflow.entity.PaperTrade;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TradeResponse(UUID id, String symbol, PaperTrade.Side side, int quantity,
                            BigDecimal unitPrice, BigDecimal totalAmount, BigDecimal realizedPnl,
                            Instant executedAt) {
    public static TradeResponse from(PaperTrade trade) {
        return new TradeResponse(trade.getId(), trade.getSymbol(), trade.getSide(), trade.getQuantity(),
                trade.getUnitPrice(), trade.getTotalAmount(), trade.getRealizedPnl(), trade.getExecutedAt());
    }
}
