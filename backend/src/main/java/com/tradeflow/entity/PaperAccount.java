package com.tradeflow.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "paper_accounts")
public class PaperAccount {
    @Id
    @Column(name = "trader_id")
    private UUID traderId;
    @Column(name = "cash_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal cashBalance;
    @Version
    @Column(nullable = false)
    private Long version;

    protected PaperAccount() {}

    public PaperAccount(UUID traderId) {
        this.traderId = traderId;
        this.cashBalance = new BigDecimal("100000.00");
    }

    public BigDecimal getCashBalance() { return cashBalance; }
}
