package com.tradeflow.orders;

import java.math.BigDecimal;

public final class OrderRules {

    public enum Type { LIMIT_BUY, LIMIT_SELL, STOP_LOSS }

    private OrderRules() {
    }

    public static boolean isEligible(Type type, BigDecimal current, BigDecimal target) {
        int comparison = current.compareTo(target);
        return switch (type) {
            case LIMIT_BUY, STOP_LOSS -> comparison <= 0;
            case LIMIT_SELL -> comparison >= 0;
        };
    }
}
