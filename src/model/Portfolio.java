package model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tracks the user's stock holdings and average purchase prices.
 * Provides helpers to compute invested amount and current portfolio value.
 */
public class Portfolio {

    /** Maps stock symbol -> quantity owned. */
    private final Map<String, Integer> holdings;

    /** Maps stock symbol -> average buy price per share. */
    private final Map<String, Double> averagePrices;

    public Portfolio() {
        this.holdings = new HashMap<>();
        this.averagePrices = new HashMap<>();
    }

    /**
     * Adds shares to the portfolio, updating the weighted average buy price.
     *
     * @param symbol        stock symbol
     * @param quantity      number of shares bought
     * @param pricePerShare purchase price per share
     */
    public void addShares(String symbol, int quantity, double pricePerShare) {
        int currentQty = holdings.getOrDefault(symbol, 0);
        double currentAvg = averagePrices.getOrDefault(symbol, 0.0);

        double totalCost = (currentQty * currentAvg) + (quantity * pricePerShare);
        int newQty = currentQty + quantity;
        double newAvg = newQty > 0 ? totalCost / newQty : 0.0;

        holdings.put(symbol, newQty);
        averagePrices.put(symbol, newAvg);
    }

    /**
     * Removes shares from the portfolio after a sell.
     * Average price is left unchanged for remaining shares.
     *
     * @param symbol   stock symbol
     * @param quantity number of shares to sell
     * @return true if the sell was possible, false if insufficient shares
     */
    public boolean removeShares(String symbol, int quantity) {
        int currentQty = holdings.getOrDefault(symbol, 0);
        if (quantity <= 0 || quantity > currentQty) {
            return false;
        }
        int remaining = currentQty - quantity;
        if (remaining == 0) {
            holdings.remove(symbol);
            averagePrices.remove(symbol);
        } else {
            holdings.put(symbol, remaining);
        }
        return true;
    }

    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol, 0);
    }

    public double getAveragePrice(String symbol) {
        return averagePrices.getOrDefault(symbol, 0.0);
    }

    public Map<String, Integer> getHoldings() {
        return Collections.unmodifiableMap(holdings);
    }

    public boolean isEmpty() {
        return holdings.isEmpty();
    }

    /**
     * Total amount originally invested across all holdings (qty * avg buy price).
     */
    public double getInvestedAmount() {
        double invested = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            invested += entry.getValue() * averagePrices.getOrDefault(entry.getKey(), 0.0);
        }
        return invested;
    }

    /**
     * Current market value of all holdings given live stock prices.
     *
     * @param marketPrices map of symbol -> current market price
     */
    public double getCurrentValue(Map<String, Double> marketPrices) {
        double value = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            double price = marketPrices.getOrDefault(entry.getKey(), 0.0);
            value += entry.getValue() * price;
        }
        return value;
    }

    /**
     * Profit or loss = current value - invested amount.
     */
    public double getProfitLoss(Map<String, Double> marketPrices) {
        return getCurrentValue(marketPrices) - getInvestedAmount();
    }

    /**
     * Clears all holdings (used when loading fresh data from file).
     */
    public void clear() {
        holdings.clear();
        averagePrices.clear();
    }

    /**
     * Directly sets a holding (used when loading from file).
     */
    public void setHolding(String symbol, int quantity, double averagePrice) {
        if (quantity <= 0) {
            holdings.remove(symbol);
            averagePrices.remove(symbol);
        } else {
            holdings.put(symbol, quantity);
            averagePrices.put(symbol, averagePrice);
        }
    }
}
