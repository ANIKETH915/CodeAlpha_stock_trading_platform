package com.tradeflow.watchlist;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class WatchlistService {

    private static final int MAX_ITEMS = 50;
    private static final int MAX_ALERTS = 50;
    private final JdbcTemplate jdbc;

    public WatchlistService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public Snapshot list(Authentication authentication) {
        UUID owner = owner(authentication, false);
        List<WatchItem> items = jdbc.query("""
                SELECT w.symbol, s.company_name, s.price, s.last_change_percent
                FROM watchlist_items w
                JOIN stock_quotes s ON s.symbol = w.symbol
                WHERE w.trader_id = ?
                ORDER BY w.created_at, w.symbol
                """, (row, index) -> new WatchItem(
                row.getString("symbol"),
                row.getString("company_name"),
                row.getBigDecimal("price"),
                row.getBigDecimal("last_change_percent")
        ), owner);
        List<Alert> alerts = jdbc.query("""
                SELECT id, symbol, direction, target_price, created_at,
                       triggered_at, triggered_price, acknowledged_at
                FROM price_alerts
                WHERE trader_id = ?
                ORDER BY created_at DESC, id
                """, (row, index) -> new Alert(
                row.getObject("id", UUID.class),
                row.getString("symbol"),
                row.getString("direction"),
                row.getBigDecimal("target_price"),
                row.getObject("created_at", OffsetDateTime.class),
                row.getObject("triggered_at", OffsetDateTime.class),
                row.getBigDecimal("triggered_price"),
                row.getObject("acknowledged_at", OffsetDateTime.class)
        ), owner);
        return new Snapshot(items, alerts);
    }

    @Transactional
    public void addItem(Authentication authentication, String rawSymbol) {
        UUID owner = owner(authentication, true);
        String symbol = normalizeSymbol(rawSymbol);
        quote(symbol, false);
        Integer exists = jdbc.queryForObject("""
                SELECT COUNT(*) FROM watchlist_items
                WHERE trader_id = ? AND symbol = ?
                """, Integer.class, owner, symbol);
        if (exists != null && exists > 0) {
            return;
        }
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM watchlist_items WHERE trader_id = ?",
                Integer.class, owner);
        if (count != null && count >= MAX_ITEMS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Watchlist limit reached");
        }
        jdbc.update("INSERT INTO watchlist_items (trader_id, symbol) VALUES (?, ?)",
                owner, symbol);
    }

    @Transactional
    public void removeItem(Authentication authentication, String rawSymbol) {
        UUID owner = owner(authentication, true);
        jdbc.update("DELETE FROM watchlist_items WHERE trader_id = ? AND symbol = ?",
                owner, normalizeSymbol(rawSymbol));
    }

    @Transactional
    public UUID createAlert(Authentication authentication, AlertRequest request) {
        UUID owner = owner(authentication, true);
        if (request == null) {
            throw badRequest("Alert details are required");
        }
        String symbol = normalizeSymbol(request.symbol());
        String direction = request.direction();
        if (!"ABOVE".equals(direction) && !"BELOW".equals(direction)) {
            throw badRequest("Direction must be ABOVE or BELOW");
        }
        BigDecimal target = normalizeTarget(request.targetPrice());
        // Lock the executable quote so creation and simulation cannot miss a threshold.
        BigDecimal current = quote(symbol, true);
        List<UUID> existing = jdbc.query("""
                SELECT id FROM price_alerts
                WHERE trader_id = ? AND symbol = ? AND direction = ? AND target_price = ?
                """, (row, index) -> row.getObject("id", UUID.class),
                owner, symbol, direction, target);
        if (!existing.isEmpty()) {
            // Identical requests reuse the existing rule, including after a lost response.
            return existing.get(0);
        }
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM price_alerts WHERE trader_id = ?", Integer.class, owner);
        if (count != null && count >= MAX_ALERTS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Price alert limit reached");
        }
        UUID id = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        boolean met = PriceAlertRules.isMet(direction, current, target);
        jdbc.update("""
                INSERT INTO price_alerts (id, trader_id, symbol, direction, target_price,
                                          created_at, triggered_at, triggered_price)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, id, owner, symbol, direction, target, now,
                met ? now : null, met ? current : null);
        return id;
    }

    @Transactional
    public void acknowledge(Authentication authentication, UUID id) {
        UUID owner = owner(authentication, true);
        int changed = jdbc.update("""
                UPDATE price_alerts SET acknowledged_at = COALESCE(acknowledged_at, CURRENT_TIMESTAMP)
                WHERE trader_id = ? AND id = ? AND triggered_at IS NOT NULL
                """, owner, id);
        if (changed == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Triggered alert not found");
        }
    }

    @Transactional
    public void removeAlert(Authentication authentication, UUID id) {
        UUID owner = owner(authentication, true);
        jdbc.update("DELETE FROM price_alerts WHERE trader_id = ? AND id = ?", owner, id);
    }

    /** Resolve only the identity authenticated by Spring Security, never an input owner ID. */
    private UUID owner(Authentication authentication, boolean lock) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in required");
        }
        String name = authentication.getName();
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Trader identity unavailable");
        }
        String suffix = lock ? " FOR UPDATE" : "";
        List<UUID> ids;
        UUID id = null;
        try {
            id = UUID.fromString(name);
        } catch (IllegalArgumentException ignored) {
            // Some authentication implementations expose the verified email instead of the ID.
        }
        if (id != null) {
            ids = jdbc.query("SELECT id FROM traders WHERE id = ?" + suffix,
                    (row, index) -> row.getObject("id", UUID.class), id);
        } else if (name.contains("@")) {
            ids = jdbc.query("SELECT id FROM traders WHERE email = ?" + suffix,
                    (row, index) -> row.getObject("id", UUID.class),
                    name.strip().toLowerCase(Locale.ROOT));
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Trader identity unavailable");
        }
        if (ids.size() != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Trader identity unavailable");
        }
        return ids.get(0);
    }

    private BigDecimal quote(String symbol, boolean lock) {
        String sql = "SELECT price FROM stock_quotes WHERE symbol = ?";
        List<BigDecimal> prices = jdbc.query(sql + (lock ? " FOR UPDATE" : ""),
                (row, index) -> row.getBigDecimal("price"), symbol);
        if (prices.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock not found");
        }
        return prices.get(0);
    }

    private static String normalizeSymbol(String value) {
        if (value == null || !value.strip().matches("[A-Za-z0-9.\\-]{1,16}")) {
            throw badRequest("Invalid stock symbol");
        }
        return value.strip().toUpperCase(Locale.ROOT);
    }

    private static BigDecimal normalizeTarget(BigDecimal value) {
        if (value == null || value.signum() <= 0 || value.scale() > 2
                || value.compareTo(new BigDecimal("99999999999999999.99")) > 0) {
            throw badRequest("Target must be positive, with at most two decimal places");
        }
        return value.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    public record AlertRequest(String symbol, String direction, BigDecimal targetPrice) {
    }

    public record WatchItem(String symbol, String companyName, BigDecimal price,
                            BigDecimal lastChangePercent) {
    }

    public record Alert(UUID id, String symbol, String direction, BigDecimal targetPrice,
                        OffsetDateTime createdAt, OffsetDateTime triggeredAt,
                        BigDecimal triggeredPrice, OffsetDateTime acknowledgedAt) {
    }

    public record Snapshot(List<WatchItem> items, List<Alert> alerts) {
    }
}
