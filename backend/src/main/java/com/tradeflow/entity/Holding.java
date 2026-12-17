package com.tradeflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@Table(name = "holdings", uniqueConstraints = @UniqueConstraint(columnNames = {"trader_id", "symbol"}))
public class Holding {
    @Id private UUID id;
    @Column(name = "trader_id", nullable = false) private UUID traderId;
    @Column(nullable = false, length = 16) private String symbol;
    @Column(nullable = false) private int quantity;
    @Column(name = "cost_basis", nullable = false, precision = 19, scale = 2)
    private BigDecimal costBasis;

    protected Holding() {}

    public Holding(UUID traderId, String symbol, int quantity, BigDecimal costBasis) {
        this.id = UUID.randomUUID();
        this.traderId = traderId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.costBasis = costBasis;
    }

    public void add(int shares, BigDecimal cost) {
        quantity = Math.addExact(quantity, shares);
        costBasis = costBasis.add(cost);
    }

    public BigDecimal remove(int shares) {
        if (shares <= 0 || shares > quantity) throw new IllegalArgumentException("Invalid sell quantity");
        BigDecimal allocated = shares == quantity ? costBasis : costBasis
                .multiply(BigDecimal.valueOf(shares))
                .divide(BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
        quantity -= shares;
        costBasis = costBasis.subtract(allocated);
        return allocated;
    }

    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public BigDecimal getCostBasis() { return costBasis; }
}
