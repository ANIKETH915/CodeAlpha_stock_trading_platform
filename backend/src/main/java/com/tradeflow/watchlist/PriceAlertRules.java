package com.tradeflow.watchlist;

import java.math.BigDecimal;

/** Threshold conditions are inclusive; each alert is evaluated against an observed quote. */
public final class PriceAlertRules {

    private PriceAlertRules() {
    }

    public static boolean isMet(String direction, BigDecimal price, BigDecimal target) {
        int comparison = price.compareTo(target);
        return switch (direction) {
            case "ABOVE" -> comparison >= 0;
            case "BELOW" -> comparison <= 0;
            default -> throw new IllegalArgumentException("Unknown alert direction");
        };
    }
}
