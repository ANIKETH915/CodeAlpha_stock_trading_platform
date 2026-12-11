package controller;

import model.Stock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Simulates the stock market with a fixed set of predefined stocks.
 * Supports price refresh with random daily percentage changes.
 */
public class StockMarket {

    private final List<Stock> stocks;
    private final Random random;

    public StockMarket() {
        this.stocks = new ArrayList<>();
        this.random = new Random();
    }

    /**
     * Loads the default predefined stocks if none have been provided yet.
     */
    public void initializeDefaultStocks() {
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
     * Replaces the current stock list with the provided list.
     */
    public void setStocks(List<Stock> newStocks) {
        stocks.clear();
        if (newStocks != null) {
            stocks.addAll(newStocks);
        }
    }

    public List<Stock> getStocks() {
        return Collections.unmodifiableList(stocks);
    }

    /**
     * Finds a stock by its symbol (case-insensitive).
     *
     * @return the matching Stock, or null if not found
     */
    public Stock getStockBySymbol(String symbol) {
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
    public Map<String, Double> getPriceMap() {
        Map<String, Double> prices = new HashMap<>();
        for (Stock stock : stocks) {
            prices.put(stock.getSymbol(), stock.getCurrentPrice());
        }
        return prices;
    }

    /**
     * Randomly adjusts each stock's price by a small percentage change
     * (between -3% and +3%) to simulate market movement.
     */
    public void refreshPrices() {
        for (Stock stock : stocks) {
            // Random change between -3.00% and +3.00%
            double changePercent = (random.nextDouble() * 6.0) - 3.0;
            // Round to 2 decimal places
            changePercent = Math.round(changePercent * 100.0) / 100.0;

            double oldPrice = stock.getCurrentPrice();
            double newPrice = oldPrice * (1.0 + changePercent / 100.0);
            // Keep price positive and rounded to 2 decimals
            newPrice = Math.max(1.0, Math.round(newPrice * 100.0) / 100.0);

            stock.setCurrentPrice(newPrice);
            stock.setDailyChangePercent(changePercent);
        }
    }
}
