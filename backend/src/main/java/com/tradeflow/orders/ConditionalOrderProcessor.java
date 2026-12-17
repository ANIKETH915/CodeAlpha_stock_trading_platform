package com.tradeflow.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ConditionalOrderProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(ConditionalOrderProcessor.class);
    private final JdbcTemplate jdbc;
    private final ConditionalOrderService orders;

    public ConditionalOrderProcessor(JdbcTemplate jdbc, ConditionalOrderService orders) {
        this.jdbc = jdbc;
        this.orders = orders;
    }

    /** Process a bounded batch after market simulation commits, one transaction per order. */
    public int processPending() {
        List<Key> eligible = jdbc.query("""
                SELECT o.trader_id, o.id FROM conditional_orders o
                JOIN stock_quotes q ON q.symbol = o.symbol
                WHERE o.status = 'PENDING'
                  AND ((o.order_type IN ('LIMIT_BUY', 'STOP_LOSS') AND q.price <= o.target_price)
                    OR (o.order_type = 'LIMIT_SELL' AND q.price >= o.target_price))
                ORDER BY o.created_at, o.trader_id, o.id LIMIT 100
                """, (row, index) -> new Key(row.getObject("trader_id", UUID.class),
                row.getObject("id", UUID.class)));
        int completed = 0;
        for (Key key : eligible) {
            try {
                if (orders.evaluate(key.owner(), key.id())) {
                    completed++;
                }
            } catch (RuntimeException failure) {
                // Keep the order pending on unexpected failures. Never retry within this transaction.
                LOG.warn("Conditional order evaluation rolled back: {}", failure.getClass().getSimpleName());
            }
        }
        return completed;
    }

    private record Key(UUID owner, UUID id) {
    }
}
