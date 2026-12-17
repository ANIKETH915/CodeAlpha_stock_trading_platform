package controller;

import model.Stock;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Simulates the stock market with a fixed set of predefined stocks.
 * Supports price refresh with random daily percentage changes.
 */
public class StockMarket {

    private static final BigDecimal MIN_PRICE = new BigDecimal("0.01");

    private final List<Stock> stocks;
    private final Random random;

    public StockMarket() {
        this.stocks = new ArrayList<>();
        this.random = new Random();
    }

    /**
     * Loads the default predefined stocks if none have been provided yet.
     */
    public synchronized void initializeDefaultStocks() {
        if (!stocks.isEmpty()) {
            return;
        }
        stocks.add(new Stock("AAPL", "Apple", 17850.00, 0.45));
        stocks.add(new Stock("TSLA", "Tesla", 24500.00, -1.20));
        stocks.add(new Stock("GOOGL", "Google", 14200.00, 0.85));
        stocks.add(new Stock("MSFT", "Microsoft", 38500.00, 0.30));
        stocks.add(new Stock("AMZN", "Amazon", 16800.00, -0.55));
    }

    /**
     * Replaces the current stock list with the provided list, rejecting nulls and duplicates.
     */
    public synchronized void setStocks(List<Stock> newStocks) {
        List<Stock> validated = new ArrayList<>();
        if (newStocks != null) {
            Set<String> seen = new HashSet<>();
            for (Stock stock : newStocks) {
                if (stock == null) {
                    throw new IllegalArgumentException("Stock entry cannot be null.");
                }
                String key = stock.getSymbol().toUpperCase(Locale.ROOT);
                if (!seen.add(key)) {
                    throw new IllegalArgumentException("Duplicate stock symbol: " + stock.getSymbol());
                }
                validated.add(stock);
            }
        }
        stocks.clear();
        stocks.addAll(validated);
    }

    public synchronized List<Stock> getStocks() {
        return List.copyOf(stocks);
    }

    /**
     * Finds a stock by its symbol (case-insensitive).
     *
     * @return the matching Stock, or null if not found
     */
    public synchronized Stock getStockBySymbol(String symbol) {
        if (symbol == null) {
            return null;
        }
        for (Stock stock : stocks) {
            if (stock.getSymbol().equalsIgnoreCase(symbol)) {
                return stock;
            }
        }
        return null;
    }

    /**
     * Returns a map of symbol -> current price for portfolio valuation.
     */
    public synchronized Map<String, Double> getPriceMap() {
        Map<String, Double> prices = new HashMap<>();
        for (Stock stock : stocks) {
            prices.put(stock.getSymbol(), stock.getCurrentPrice());
        }
        return prices;
    }

    /**
     * Randomly adjusts each stock's price by a small percentage change
     * (between -3% and +3%) and records the actual percentage move.
     */
    public synchronized void refreshPrices() {
        for (Stock stock : stocks) {
            double rawPct = (random.nextDouble() * 6.0) - 3.0;
            BigDecimal oldPrice = stock.getPriceDecimal();
            BigDecimal factor = BigDecimal.ONE.add(
                    BigDecimal.valueOf(rawPct).divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
            BigDecimal newPrice = oldPrice.multiply(factor).setScale(2, RoundingMode.HALF_UP);
            if (newPrice.compareTo(MIN_PRICE) < 0) {
                newPrice = MIN_PRICE;
            }
            BigDecimal actualChange = newPrice.subtract(oldPrice)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(oldPrice, 2, RoundingMode.HALF_UP);

            stock.setCurrentPrice(newPrice.doubleValue());
            stock.setDailyChangePercent(actualChange.doubleValue());
        }
    }
}
