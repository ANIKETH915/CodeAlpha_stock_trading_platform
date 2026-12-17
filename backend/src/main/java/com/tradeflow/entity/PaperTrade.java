package com.tradeflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "paper_trades")
public class PaperTrade {
    public enum Side { BUY, SELL }
    @Id private UUID id;
    @Column(name = "trader_id", nullable = false) private UUID traderId;
    @Column(nullable = false, length = 16) private String symbol;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 4) private Side side;
    @Column(nullable = false) private int quantity;
    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2) private BigDecimal unitPrice;
    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2) private BigDecimal totalAmount;
    @Column(name = "realized_pnl", nullable = false, precision = 19, scale = 2) private BigDecimal realizedPnl;
    @Column(name = "executed_at", nullable = false) private Instant executedAt;

    @Column(name = "request_key")
    private UUID requestKey;

    @Column(name = "resulting_cash", precision = 19, scale = 2)
    private BigDecimal resultingCash;

    protected PaperTrade() {}

    public PaperTrade(UUID traderId, String symbol, Side side, int quantity,
                      BigDecimal unitPrice, BigDecimal totalAmount, BigDecimal realizedPnl) {
        this.id = UUID.randomUUID();
        this.traderId = traderId;
        this.symbol = symbol;
        this.side = side;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.realizedPnl = realizedPnl;
        this.executedAt = Instant.now();
    }

    public void recordRequest(UUID key, BigDecimal cash) {
        if (key == null || cash == null || requestKey != null) {
            throw new IllegalArgumentException("Invalid trade receipt");
        }
        requestKey = key;
        resultingCash = cash;
        // Match the database timestamp precision so a replay returns the same receipt.
        executedAt = executedAt.truncatedTo(ChronoUnit.MICROS);
    }

    public BigDecimal getResultingCash() {
        return resultingCash;
    }

    public UUID getId() { return id; }
    public String getSymbol() { return symbol; }
    public Side getSide() { return side; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getRealizedPnl() { return realizedPnl; }
    public Instant getExecutedAt() { return executedAt; }
}
