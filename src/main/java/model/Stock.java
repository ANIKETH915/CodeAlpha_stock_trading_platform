package model;

/**
 * Represents a single stock listed on the simulated market.
 * Holds symbol, company name, current price, and daily percentage change.
 */
public class Stock {

    private final String symbol;
    private final String company;
    private double currentPrice;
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
        this.symbol = symbol;
        this.company = company;
        this.currentPrice = currentPrice;
        this.dailyChangePercent = dailyChangePercent;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompany() {
        return company;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public double getDailyChangePercent() {
        return dailyChangePercent;
    }

    public void setDailyChangePercent(double dailyChangePercent) {
        this.dailyChangePercent = dailyChangePercent;
    }

    /**
     * Serializes this stock to a pipe-delimited line for file storage.
     */
    public String toFileString() {
        return symbol + "|" + company + "|" + currentPrice + "|" + dailyChangePercent;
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
        String[] parts = line.split("\\|");
        if (parts.length < 4) {
            return null;
        }
        try {
            return new Stock(
                    parts[0].trim(),
                    parts[1].trim(),
                    Double.parseDouble(parts[2].trim()),
                    Double.parseDouble(parts[3].trim())
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return symbol + " - " + company;
    }
}
