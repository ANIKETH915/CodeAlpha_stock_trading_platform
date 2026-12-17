package model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Tracks the user's stock holdings and average purchase prices.
 * Provides helpers to compute invested amount and current portfolio value.
 */
public class Portfolio {

    private static final int MONEY_SCALE = 2;

    /** Maps stock symbol -> quantity owned. */
    private final Map<String, Integer> holdings;

    /** Maps stock symbol -> weighted average buy price per share. */
    private final Map<String, BigDecimal> averagePrices;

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
        String validSymbol = validateSymbol(symbol);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        BigDecimal purchasePrice = validatePositivePrice(pricePerShare);
        addSharesDecimal(validSymbol, quantity, purchasePrice);
    }

    public void addSharesDecimal(String symbol, int quantity, BigDecimal purchasePrice) {
        String validSymbol = validateSymbol(symbol);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        if (purchasePrice == null || purchasePrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be a positive value.");
        }

        int currentQty = holdings.getOrDefault(validSymbol, 0);
        BigDecimal currentAvg = averagePrices.getOrDefault(validSymbol, BigDecimal.ZERO);

        int newQty = Math.addExact(currentQty, quantity);
        BigDecimal existingCost = currentAvg.multiply(BigDecimal.valueOf(currentQty));
        BigDecimal addedCost = purchasePrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal newAvg = existingCost.add(addedCost)
                .divide(BigDecimal.valueOf(newQty), MathContext.DECIMAL128);

        holdings.put(validSymbol, newQty);
        averagePrices.put(validSymbol, newAvg);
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
        if (symbol == null || symbol.isBlank() || quantity <= 0) {
            return false;
        }
        String validSymbol = symbol.trim().toUpperCase(Locale.ROOT);
        int currentQty = holdings.getOrDefault(validSymbol, 0);
        if (quantity > currentQty) {
            return false;
        }
        int remaining = currentQty - quantity;
        if (remaining == 0) {
            holdings.remove(validSymbol);
            averagePrices.remove(validSymbol);
        } else {
            holdings.put(validSymbol, remaining);
        }
        return true;
    }

    public int getQuantity(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            return 0;
        }
        return holdings.getOrDefault(symbol.trim().toUpperCase(Locale.ROOT), 0);
    }

    public double getAveragePrice(String symbol) {
        return getAveragePriceDecimal(symbol).doubleValue();
    }

    public BigDecimal getAveragePriceDecimal(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            return BigDecimal.ZERO;
        }
        return averagePrices.getOrDefault(symbol.trim().toUpperCase(Locale.ROOT), BigDecimal.ZERO);
    }

    public Map<String, Integer> getHoldings() {
        return Map.copyOf(holdings);
    }

    public boolean isEmpty() {
        return holdings.isEmpty();
    }

    /**
     * Total amount originally invested across all holdings (qty * avg buy price).
     */
    public double getInvestedAmount() {
        return calculateInvestedAmount().doubleValue();
    }

    /**
     * Current market value of all holdings given live stock prices.
     *
     * @param marketPrices map of symbol -> current market price
     */
    public double getCurrentValue(Map<String, Double> marketPrices) {
        return calculateCurrentValue(marketPrices).doubleValue();
    }

    /**
     * Profit or loss = current value - invested amount.
     */
    public double getProfitLoss(Map<String, Double> marketPrices) {
        BigDecimal current = calculateCurrentValue(marketPrices);
        BigDecimal invested = calculateInvestedAmount();
        return current.subtract(invested).setScale(MONEY_SCALE, RoundingMode.HALF_UP).doubleValue();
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
        if (!Double.isFinite(averagePrice)) {
            throw new IllegalArgumentException("Average price must be finite.");
        }
        setHolding(symbol, quantity, BigDecimal.valueOf(averagePrice));
    }

    public void setHolding(String symbol, int quantity, BigDecimal averagePrice) {
        String validSymbol = validateSymbol(symbol);
        if (quantity < 0) {
            throw new IllegalArgumentException("Holding quantity cannot be negative.");
        }
        if (quantity == 0) {
            if (averagePrice == null || averagePrice.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Average price must be non-negative.");
            }
            holdings.remove(validSymbol);
            averagePrices.remove(validSymbol);
            return;
        }
        if (averagePrice == null || averagePrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive.");
        }
        holdings.put(validSymbol, quantity);
        averagePrices.put(validSymbol, averagePrice);
    }

    public BigDecimal getHoldingProfitLossDecimal(String symbol, double marketPrice) {
        int qty = getQuantity(symbol);
        if (qty <= 0 || !Double.isFinite(marketPrice) || marketPrice <= 0.0) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }
        BigDecimal avg = getAveragePriceDecimal(symbol);
        return BigDecimal.valueOf(marketPrice).subtract(avg)
                .multiply(BigDecimal.valueOf(qty))
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateInvestedAmount() {
        BigDecimal invested = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            BigDecimal avg = averagePrices.getOrDefault(entry.getKey(), BigDecimal.ZERO);
            invested = invested.add(avg.multiply(BigDecimal.valueOf(entry.getValue())));
        }
        return invested.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateCurrentValue(Map<String, Double> marketPrices) {
        if (marketPrices == null || marketPrices.isEmpty()) {
            return BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }
        BigDecimal value = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Double rawPrice = marketPrices.get(entry.getKey());
            if (rawPrice == null) {
                for (Map.Entry<String, Double> p : marketPrices.entrySet()) {
                    if (p.getKey() != null && p.getKey().equalsIgnoreCase(entry.getKey())) {
                        rawPrice = p.getValue();
                        break;
                    }
                }
            }
            if (rawPrice != null && Double.isFinite(rawPrice) && rawPrice > 0.0) {
                BigDecimal price = BigDecimal.valueOf(rawPrice);
                value = value.add(price.multiply(BigDecimal.valueOf(entry.getValue())));
            }
        }
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private static String validateSymbol(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Stock symbol cannot be null or blank.");
        }
        String trimmed = symbol.trim().toUpperCase(Locale.ROOT);
        if (trimmed.indexOf('|') >= 0 || trimmed.indexOf('\n') >= 0 || trimmed.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("Stock symbol cannot contain '|', '\\n', or '\\r'.");
        }
        return trimmed;
    }

    private static BigDecimal validatePositivePrice(double price) {
        if (!Double.isFinite(price) || price <= 0.0) {
            throw new IllegalArgumentException("Price must be a positive finite value.");
        }
        return BigDecimal.valueOf(price);
    }
}
