package com.tradeflow.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class MarketSimulationService {

    private static final Duration INTERVAL = Duration.ofMinutes(5);
    private static final BigDecimal MIN_PRICE = new BigDecimal("0.01");
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999999999999.99");
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final JdbcTemplate jdbc;

    public MarketSimulationService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Update executable simulated quotes and their history in the same transaction. */
    @Transactional
    public int advance(Instant now) {
        // A stable lock order prevents two scheduler instances from double-advancing quotes.
        List<Quote> quotes = jdbc.query("""
                SELECT symbol, price, updated_at
                FROM stock_quotes
                ORDER BY symbol
                FOR UPDATE
                """, (row, index) -> new Quote(
                        row.getString("symbol"),
                        row.getBigDecimal("price"),
                        row.getObject("updated_at", OffsetDateTime.class).toInstant()
                ));

        OffsetDateTime recordedAt = now.atOffset(ZoneOffset.UTC);
        int updated = 0;
        for (Quote quote : quotes) {
            if (now.isBefore(quote.updatedAt().plus(INTERVAL))) {
                continue;
            }

            // At most +/- 0.5% per recorded simulated step, before rounding.
            int basisPoints = ThreadLocalRandom.current().nextInt(-50, 51);
            BigDecimal factor = BigDecimal.ONE.add(BigDecimal.valueOf(basisPoints, 4));
            BigDecimal price = quote.price().multiply(factor)
                    .setScale(2, RoundingMode.HALF_UP)
                    .max(MIN_PRICE)
                    .min(MAX_PRICE);
            BigDecimal change = price.subtract(quote.price()).multiply(ONE_HUNDRED)
                    .divide(quote.price(), 4, RoundingMode.HALF_UP);

            jdbc.update("""
                    UPDATE stock_quotes
                    SET price = ?, last_change_percent = ?, updated_at = ?
                    WHERE symbol = ?
                    """, price, change, recordedAt, quote.symbol());
            jdbc.update("""
                    INSERT INTO market_price_history (symbol, recorded_at, price)
                    VALUES (?, ?, ?)
                    """, quote.symbol(), recordedAt, price);
            // Trigger one-time alerts atomically with the recorded price observation.
            jdbc.update("""
                    UPDATE price_alerts
                    SET triggered_at = ?, triggered_price = ?
                    WHERE symbol = ? AND triggered_at IS NULL
                      AND ((direction = 'ABOVE' AND target_price <= ?)
                        OR (direction = 'BELOW' AND target_price >= ?))
                    """, recordedAt, price, quote.symbol(), price, price);
            updated++;
        }

        if (updated > 0) {
            jdbc.update(
                    "DELETE FROM market_price_history WHERE recorded_at < ?",
                    now.minus(Duration.ofDays(7)).atOffset(ZoneOffset.UTC)
            );
        }
        return updated;
    }

    private record Quote(String symbol, BigDecimal price, Instant updatedAt) {
    }
}
