package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Represents a single stock listed on the simulated market.
 * Holds symbol, company name, current price, and daily percentage change.
 */
public class Stock {

    private static final int PRICE_SCALE = 2;

    private final String symbol;
    private final String company;
    private BigDecimal currentPrice;
    private double dailyChangePercent;

    /**
     * Creates a stock with the given market data.
     *
     * @param symbol             ticker symbol (e.g. AAPL)
     * @param company            full company name
     * @param currentPrice       latest price in INR
     * @param dailyChangePercent daily percentage change (can be negative)
     */
    public Stock(String symbol, String company, double currentPrice, double dailyChangePercent) {
        this.symbol = validateText(symbol, "Stock symbol").toUpperCase(Locale.ROOT);
        this.company = validateText(company, "Company name");
        this.currentPrice = validateAndRoundPrice(currentPrice);
        this.dailyChangePercent = validatePercentage(dailyChangePercent);
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompany() {
        return company;
    }

    public BigDecimal getPriceDecimal() {
        return currentPrice;
    }

    public double getCurrentPrice() {
        return currentPrice.doubleValue();
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = validateAndRoundPrice(currentPrice);
    }

    public double getDailyChangePercent() {
        return dailyChangePercent;
    }

    public void setDailyChangePercent(double dailyChangePercent) {
        this.dailyChangePercent = validatePercentage(dailyChangePercent);
    }

    /**
     * Serializes this stock to a pipe-delimited line for file storage.
     */
    public String toFileString() {
        return symbol + "|" + company + "|" + currentPrice.toPlainString() + "|" + dailyChangePercent;
    }

    /**
     * Parses a pipe-delimited line into a Stock instance.
     *
     * @param line file line in format SYMBOL|COMPANY|PRICE|CHANGE
     * @return a new Stock, or null if the line is invalid
     */
    public static Stock fromFileString(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) {
            return null;
        }
        try {
            return new Stock(
                    parts[0].trim(),
                    parts[1].trim(),
                    Double.parseDouble(parts[2].trim()),
                    Double.parseDouble(parts[3].trim())
            );
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return symbol + " - " + company;
    }

    private static String validateText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank.");
        }
        String trimmed = value.trim();
        if (trimmed.indexOf('|') >= 0 || trimmed.indexOf('\n') >= 0 || trimmed.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(fieldName + " cannot contain '|', '\\n', or '\\r'.");
        }
        return trimmed;
    }

    private static BigDecimal validateAndRoundPrice(double price) {
        if (!Double.isFinite(price) || price <= 0.0) {
            throw new IllegalArgumentException("Stock price must be a positive finite value.");
        }
        BigDecimal rounded = BigDecimal.valueOf(price).setScale(PRICE_SCALE, RoundingMode.HALF_UP);
        if (rounded.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Stock price must be at least 0.01.");
        }
        return rounded;
    }

    private static double validatePercentage(double changePercent) {
        if (!Double.isFinite(changePercent) || changePercent <= -100.0) {
            throw new IllegalArgumentException("Daily change percent must be finite and greater than -100.0.");
        }
        return changePercent;
    }
}
