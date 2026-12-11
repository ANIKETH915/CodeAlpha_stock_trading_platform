package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single buy or sell transaction executed by the user.
 */
public class Transaction {

    public enum Type {
        BUY, SELL
    }

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Type type;
    private final String symbol;
    private final int quantity;
    private final double pricePerShare;
    private final double totalAmount;
    private final LocalDateTime timestamp;

    /**
     * Creates a transaction with the current timestamp.
     */
    public Transaction(Type type, String symbol, int quantity, double pricePerShare) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = quantity * pricePerShare;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Creates a transaction with an explicit timestamp (used when loading from file).
     */
    public Transaction(Type type, String symbol, int quantity, double pricePerShare,
                       double totalAmount, LocalDateTime timestamp) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = totalAmount;
        this.timestamp = timestamp;
    }

    public Type getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPricePerShare() {
        return pricePerShare;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    /**
     * Serializes this transaction to a pipe-delimited line for file storage.
     * Format: TYPE|SYMBOL|QTY|PRICE|TOTAL|TIMESTAMP
     */
    public String toFileString() {
        return type.name() + "|" + symbol + "|" + quantity + "|"
                + pricePerShare + "|" + totalAmount + "|" + getFormattedTimestamp();
    }

    /**
     * Parses a pipe-delimited line into a Transaction instance.
     *
     * @param line file line in format TYPE|SYMBOL|QTY|PRICE|TOTAL|TIMESTAMP
     * @return a new Transaction, or null if the line is invalid
     */
    public static Transaction fromFileString(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split("\\|");
        if (parts.length < 6) {
            return null;
        }
        try {
            Type type = Type.valueOf(parts[0].trim().toUpperCase());
            String symbol = parts[1].trim();
            int quantity = Integer.parseInt(parts[2].trim());
            double price = Double.parseDouble(parts[3].trim());
            double total = Double.parseDouble(parts[4].trim());
            LocalDateTime time = LocalDateTime.parse(parts[5].trim(), FORMATTER);
            return new Transaction(type, symbol, quantity, price, total, time);
        } catch (Exception e) {
            return null;
        }
    }
}
