package com.tradeflow.service;

import com.tradeflow.dto.HoldingResponse;
import com.tradeflow.dto.PortfolioResponse;
import com.tradeflow.dto.TradeExecutionResponse;
import com.tradeflow.dto.TradeHistoryResponse;
import com.tradeflow.dto.TradeRequest;
import com.tradeflow.dto.TradeResponse;
import com.tradeflow.entity.Holding;
import com.tradeflow.entity.PaperAccount;
import com.tradeflow.entity.PaperTrade;
import com.tradeflow.entity.StockQuote;
import com.tradeflow.repository.HoldingRepository;
import com.tradeflow.repository.PaperAccountRepository;
import com.tradeflow.repository.PaperTradeRepository;
import com.tradeflow.repository.StockQuoteRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class TradingService {
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal MAX_MONEY = new BigDecimal("99999999999999999.99");
    private final PaperAccountRepository accounts;
    private final StockQuoteRepository quotes;
    private final HoldingRepository holdings;
    private final PaperTradeRepository trades;

    public TradingService(PaperAccountRepository accounts, StockQuoteRepository quotes,
                          HoldingRepository holdings, PaperTradeRepository trades) {
        this.accounts = accounts;
        this.quotes = quotes;
        this.holdings = holdings;
        this.trades = trades;
    }

    @Transactional
    public TradeExecutionResponse execute(UUID traderId, TradeRequest request, PaperTrade.Side side) {
        return execute(traderId, request, side, null);
    }

    @Transactional
    public TradeExecutionResponse execute(UUID traderId, TradeRequest request,
                                          PaperTrade.Side side, UUID requestKey) {
        // Every account mutation starts with the same row lock, serializing trades per trader.
        PaperAccount account = lockedAccount(traderId);
        if (request == null || request.symbol() == null || request.quantity() == null
                || request.quantity() < 1 || request.quantity() > 1_000_000 || side == null) {
            throw failure(HttpStatus.BAD_REQUEST, "Invalid trade request");
        }
        String symbol = request.symbol().toUpperCase(Locale.ROOT);
        if (requestKey != null) {
            var previous = trades.findByTraderIdAndRequestKey(traderId, requestKey);
            if (previous.isPresent()) {
                PaperTrade trade = previous.get();
                if (!trade.getSymbol().equals(symbol) || trade.getSide() != side
                        || trade.getQuantity() != request.quantity()) {
                    throw failure(HttpStatus.CONFLICT, "Request ID already used for a different trade");
                }
                return new TradeExecutionResponse(
                        TradeResponse.from(trade), trade.getResultingCash(), "INR");
            }
        }
        StockQuote quote = quotes.findById(symbol)
                .orElseThrow(() -> failure(HttpStatus.NOT_FOUND, "Unknown stock symbol"));
        int quantity = request.quantity();
        BigDecimal price = quote.getPrice();
        BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
        if (total.compareTo(MAX_MONEY) > 0) throw failure(HttpStatus.CONFLICT, "Trade amount exceeds account limits");
        Holding holding = holdings.findByTraderIdAndSymbol(traderId, symbol).orElse(null);
        BigDecimal realized = ZERO;

        if (side == PaperTrade.Side.BUY) {
            if (account.getCashBalance().compareTo(total) < 0) {
                throw failure(HttpStatus.CONFLICT, "Insufficient virtual cash");
            }
            if (holding == null) {
                holdings.save(new Holding(traderId, symbol, quantity, total));
            } else {
                if ((long) holding.getQuantity() + quantity > Integer.MAX_VALUE
                        || holding.getCostBasis().add(total).compareTo(MAX_MONEY) > 0) {
                    throw failure(HttpStatus.CONFLICT, "Holding exceeds account limits");
                }
                holding.add(quantity, total);
            }
            account.debit(total);
        } else {
            if (holding == null || holding.getQuantity() < quantity) {
                throw failure(HttpStatus.CONFLICT, "Insufficient shares");
            }
            if (account.getCashBalance().add(total).compareTo(MAX_MONEY) > 0) {
                throw failure(HttpStatus.CONFLICT, "Cash balance exceeds account limits");
            }
            BigDecimal allocatedCost = holding.remove(quantity);
            realized = total.subtract(allocatedCost);
            if (holding.getQuantity() == 0) holdings.delete(holding);
            account.credit(total);
        }
        PaperTrade trade = new PaperTrade(traderId, symbol, side, quantity, price, total, realized);
        if (requestKey != null) {
            trade.recordRequest(requestKey, account.getCashBalance());
        }
        trade = trades.save(trade);
        return new TradeExecutionResponse(TradeResponse.from(trade), account.getCashBalance(), "INR");
    }

    /** Called only from an order transaction that has locked the account and executable quote. */
    @Transactional(propagation = Propagation.MANDATORY,
            noRollbackFor = ResponseStatusException.class)
    public TradeExecutionResponse executeConditional(UUID traderId, TradeRequest request,
                                                     PaperTrade.Side side) {
        // Business rejections in execute occur before any account or holding mutation.
        // Unexpected persistence failures still roll back the entire order transaction.
        TradeExecutionResponse result = execute(traderId, request, side);
        trades.flush();
        return result;
    }

    @Transactional(readOnly = true)
    public TradeExecutionResponse receipt(UUID traderId, UUID key) {
        PaperTrade trade = trades.findByTraderIdAndRequestKey(traderId, key)
                .orElseThrow(() -> failure(HttpStatus.NOT_FOUND, "Receipt not found"));
        return new TradeExecutionResponse(
                TradeResponse.from(trade), trade.getResultingCash(), "INR");
    }

    // Use the same account lock for a coherent cash/holdings snapshot during concurrent trades.
    @Transactional
    public PortfolioResponse portfolio(UUID traderId) {
        PaperAccount account = lockedAccount(traderId);
        List<Holding> positions = holdings.findAllByTraderIdOrderBySymbolAsc(traderId);
        Map<String, StockQuote> prices = new HashMap<>();
        quotes.findAllById(positions.stream().map(Holding::getSymbol).toList())
                .forEach(quote -> prices.put(quote.getSymbol(), quote));
        List<HoldingResponse> items = new ArrayList<>();
        BigDecimal invested = ZERO;
        BigDecimal value = ZERO;
        for (Holding position : positions) {
            StockQuote quote = prices.get(position.getSymbol());
            if (quote == null) throw failure(HttpStatus.INTERNAL_SERVER_ERROR, "Holding quote unavailable");
            BigDecimal cost = position.getCostBasis();
            BigDecimal qty = BigDecimal.valueOf(position.getQuantity());
            BigDecimal marketValue = quote.getPrice().multiply(qty);
            items.add(new HoldingResponse(position.getSymbol(), quote.getCompanyName(), position.getQuantity(),
                    cost.divide(qty, 4, RoundingMode.HALF_UP), cost, quote.getPrice(),
                    marketValue, marketValue.subtract(cost)));
            invested = invested.add(cost);
            value = value.add(marketValue);
        }
        BigDecimal realized = Optional.ofNullable(trades.sumRealizedPnl(traderId)).orElse(ZERO);
        BigDecimal unrealized = value.subtract(invested);
        return new PortfolioResponse(account.getCashBalance(), invested, value, account.getCashBalance().add(value),
                realized, unrealized, realized.add(unrealized), "INR", List.copyOf(items));
    }

    @Transactional(readOnly = true)
    public TradeHistoryResponse history(UUID traderId, int page, int size) {
        if (!accounts.existsById(traderId)) throw failure(HttpStatus.UNAUTHORIZED, "Account unavailable");
        if (page < 0 || page > 100_000 || size < 1 || size > 100) {
            throw failure(HttpStatus.BAD_REQUEST, "Invalid pagination");
        }
        var results = trades.findAllByTraderId(traderId,
                PageRequest.of(page, size, Sort.by(Sort.Order.desc("executedAt"), Sort.Order.desc("id"))));
        return new TradeHistoryResponse(results.map(TradeResponse::from).getContent(), page, size,
                results.getTotalElements(), results.getTotalPages());
    }

    private PaperAccount lockedAccount(UUID id) {
        return accounts.findLockedByTraderId(id)
                .orElseThrow(() -> failure(HttpStatus.UNAUTHORIZED, "Account unavailable"));
    }

    private static ResponseStatusException failure(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
