package com.tradeflow.service;

import com.tradeflow.dto.PriceHistoryResponse;
import com.tradeflow.dto.PricePoint;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;

@Service
public class PriceHistoryService {

    private final JdbcTemplate jdbc;

    public PriceHistoryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public PriceHistoryResponse getHistory(String symbol, String range) {
        String normalized = symbol.strip().toUpperCase(Locale.ROOT);
        Duration window = switch (range) {
            case "1H" -> Duration.ofHours(1);
            case "1D" -> Duration.ofDays(1);
            case "7D" -> Duration.ofDays(7);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid range");
        };

        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM stock_quotes WHERE symbol = ?", Integer.class, normalized
        );
        if (count == null || count == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock not found");
        }

        OffsetDateTime cutoff = Instant.now().minus(window).atOffset(ZoneOffset.UTC);
        List<PricePoint> points = jdbc.query("""
                SELECT recorded_at, price
                FROM market_price_history
                WHERE symbol = ? AND recorded_at >= ?
                ORDER BY recorded_at ASC
                """, (row, index) -> new PricePoint(
                        row.getObject("recorded_at", OffsetDateTime.class).toInstant(),
                        row.getBigDecimal("price")
                ), normalized, cutoff);

        return new PriceHistoryResponse(normalized, "INR", "SIMULATED", List.copyOf(points));
    }
}
