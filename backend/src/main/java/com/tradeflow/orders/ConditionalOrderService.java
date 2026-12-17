package com.tradeflow.orders;

import com.tradeflow.dto.TradeRequest;
import com.tradeflow.entity.PaperTrade;
import com.tradeflow.repository.PaperAccountRepository;
import com.tradeflow.service.TradingService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ConditionalOrderService {

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999999999999.99");
    private static final int MAX_PENDING = 50;
    private final JdbcTemplate jdbc;
    private final PaperAccountRepository accounts;
    private final TradingService trading;

    public ConditionalOrderService(JdbcTemplate jdbc, PaperAccountRepository accounts,
                                   TradingService trading) {
        this.jdbc = jdbc;
        this.accounts = accounts;
        this.trading = trading;
    }

    @Transactional(readOnly = true)
    public List<Order> list(UUID owner) {
        if (!accounts.existsById(owner)) {
            throw failure(HttpStatus.UNAUTHORIZED, "Account unavailable");
        }
        return jdbc.query("""
                SELECT * FROM conditional_orders WHERE trader_id = ?
                ORDER BY CASE WHEN status = 'PENDING' THEN 0 ELSE 1 END, created_at DESC, id
                LIMIT 100
                """, ConditionalOrderService::mapOrder, owner);
    }

    @Transactional
    public Order create(UUID owner, Request request) {
        Validated input = validate(request);
        lockAccount(owner);
        Order previous = find(owner, input.id());
        if (previous != null) {
            if (!previous.symbol().equals(input.symbol()) || previous.type() != input.type()
                    || previous.quantity() != input.quantity()
                    || previous.targetPrice().compareTo(input.target()) != 0) {
                throw failure(HttpStatus.CONFLICT, "Request ID already used for a different order");
            }
            return previous;
        }
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*) FROM conditional_orders WHERE trader_id = ? AND status = 'PENDING'
                """, Integer.class, owner);
        if (count != null && count >= MAX_PENDING) {
            throw failure(HttpStatus.CONFLICT, "Pending order limit reached (50)");
        }
        BigDecimal price = lockQuote(input.symbol());
        jdbc.update("""
                INSERT INTO conditional_orders
                    (trader_id, id, symbol, order_type, quantity, target_price, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?, 'PENDING', ?)
                """, owner, input.id(), input.symbol(), input.type().name(), input.quantity(),
                input.target(), now());
        Order order = find(owner, input.id());
        fillIfEligible(owner, order, price);
        return find(owner, input.id());
    }

    @Transactional
    public Order cancel(UUID owner, UUID id) {
        lockAccount(owner);
        Order order = find(owner, id);
        if (order == null) {
            throw failure(HttpStatus.NOT_FOUND, "Order not found");
        }
        if (order.status().equals("CANCELLED")) {
            return order;
        }
        if (!order.status().equals("PENDING")) {
            throw failure(HttpStatus.CONFLICT, "Only pending orders can be cancelled");
        }
        int changed = jdbc.update("""
                UPDATE conditional_orders SET status = 'CANCELLED', completed_at = ?
                WHERE trader_id = ? AND id = ? AND status = 'PENDING'
                """, now(), owner, id);
        requireOne(changed);
        return find(owner, id);
    }

    @Transactional
    public boolean evaluate(UUID owner, UUID id) {
        // Always lock account before quote. Market simulation commits before this call.
        lockAccount(owner);
        Order order = find(owner, id);
        if (order == null || !order.status().equals("PENDING")) {
            return false;
        }
        return fillIfEligible(owner, order, lockQuote(order.symbol()));
    }

    private boolean fillIfEligible(UUID owner, Order order, BigDecimal price) {
        if (!OrderRules.isEligible(order.type(), price, order.targetPrice())) {
            return false;
        }
        PaperTrade.Side side = order.type() == OrderRules.Type.LIMIT_BUY
                ? PaperTrade.Side.BUY : PaperTrade.Side.SELL;
        try {
            var execution = trading.executeConditional(owner,
                    new TradeRequest(order.symbol(), order.quantity()), side);
            if (execution.trade().unitPrice().compareTo(price) != 0) {
                throw new IllegalStateException("Executable quote changed under lock");
            }
            int rows = jdbc.update("""
                    UPDATE conditional_orders
                    SET status = 'FILLED', completed_at = ?, trade_id = ?, execution_price = ?
                    WHERE trader_id = ? AND id = ? AND status = 'PENDING'
                    """, now(), execution.trade().id(), execution.trade().unitPrice(),
                    owner, order.id());
            requireOne(rows);
        } catch (ResponseStatusException rejection) {
            // Only expected pre-mutation business conflicts become terminal rejections.
            if (!rejection.getStatusCode().equals(HttpStatus.CONFLICT)) {
                throw rejection;
            }
            int rows = jdbc.update("""
                    UPDATE conditional_orders
                    SET status = 'REJECTED', completed_at = ?, rejection_reason = ?
                    WHERE trader_id = ? AND id = ? AND status = 'PENDING'
                    """, now(), rejection.getReason(), owner, order.id());
            requireOne(rows);
        }
        return true;
    }

    private void lockAccount(UUID owner) {
        accounts.findLockedByTraderId(owner).orElseThrow(() ->
                failure(HttpStatus.UNAUTHORIZED, "Account unavailable"));
    }

    private BigDecimal lockQuote(String symbol) {
        List<BigDecimal> prices = jdbc.query("""
                SELECT price FROM stock_quotes WHERE symbol = ? FOR UPDATE
                """, (row, index) -> row.getBigDecimal("price"), symbol);
        if (prices.isEmpty()) {
            throw failure(HttpStatus.NOT_FOUND, "Unknown stock symbol");
        }
        return prices.get(0);
    }

    private Order find(UUID owner, UUID id) {
        List<Order> orders = jdbc.query("""
                SELECT * FROM conditional_orders WHERE trader_id = ? AND id = ?
                """, ConditionalOrderService::mapOrder, owner, id);
        return orders.isEmpty() ? null : orders.get(0);
    }

    private static Order mapOrder(ResultSet row, int index) throws SQLException {
        return new Order(row.getObject("id", UUID.class), row.getString("symbol"),
                OrderRules.Type.valueOf(row.getString("order_type")), row.getInt("quantity"),
                row.getBigDecimal("target_price"), row.getString("status"),
                row.getObject("created_at", OffsetDateTime.class),
                row.getObject("completed_at", OffsetDateTime.class),
                row.getObject("trade_id", UUID.class), row.getBigDecimal("execution_price"),
                row.getString("rejection_reason"));
    }

    private static Validated validate(Request request) {
        if (request == null || request.id() == null || request.type() == null
                || request.symbol() == null || !request.symbol().matches("[A-Za-z0-9.\\-]{1,16}")
                || request.quantity() == null || request.targetPrice() == null) {
            throw failure(HttpStatus.BAD_REQUEST, "Invalid order fields");
        }
        int quantity;
        try {
            quantity = request.quantity().intValueExact();
        } catch (ArithmeticException invalid) {
            throw failure(HttpStatus.BAD_REQUEST, "Quantity must be a whole number");
        }
        BigDecimal target = request.targetPrice();
        if (quantity < 1 || quantity > 1_000_000 || target.signum() <= 0
                || target.scale() > 2 || target.compareTo(MAX_PRICE) > 0) {
            throw failure(HttpStatus.BAD_REQUEST, "Invalid quantity or target price");
        }
        OrderRules.Type type;
        try {
            type = OrderRules.Type.valueOf(request.type());
        } catch (IllegalArgumentException invalid) {
            throw failure(HttpStatus.BAD_REQUEST, "Invalid conditional order type");
        }
        return new Validated(request.id(), request.symbol().toUpperCase(Locale.ROOT),
                type, quantity, target.setScale(2, RoundingMode.UNNECESSARY));
    }

    private static void requireOne(int rows) {
        if (rows != 1) {
            throw new IllegalStateException("Conditional order transition failed");
        }
    }

    private static OffsetDateTime now() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }

    private static ResponseStatusException failure(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    public record Request(UUID id, String symbol, String type, BigDecimal quantity,
                          BigDecimal targetPrice) {
    }

    private record Validated(UUID id, String symbol, OrderRules.Type type, int quantity,
                             BigDecimal target) {
    }

    public record Order(UUID id, String symbol, OrderRules.Type type, int quantity,
                        BigDecimal targetPrice, String status, OffsetDateTime createdAt,
                        OffsetDateTime completedAt, UUID tradeId, BigDecimal executionPrice,
                        String rejectionReason) {
    }
}
