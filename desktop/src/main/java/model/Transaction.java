package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Represents a single buy or sell transaction executed by the user.
 */
public class Transaction {

    public enum Type {
        BUY, SELL
    }

    private static final int MONEY_SCALE = 2;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Type type;
    private final String symbol;
    private final int quantity;
    private final BigDecimal pricePerShare;
    private final BigDecimal totalAmount;
    private final LocalDateTime timestamp;

    /**
     * Creates a transaction with the current timestamp.
     */
    public Transaction(Type type, String symbol, int quantity, double pricePerShare) {
        this.type = Objects.requireNonNull(type, "Transaction type cannot be null.");
        this.symbol = validateSymbol(symbol);
        this.quantity = validateQuantity(quantity);
        this.pricePerShare = validateAndRoundMoney(pricePerShare, "Price per share");
        this.totalAmount = this.pricePerShare.multiply(BigDecimal.valueOf(quantity))
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Creates a transaction with an explicit timestamp (used when loading from file).
     */
    public Transaction(Type type, String symbol, int quantity, double pricePerShare,
                       double totalAmount, LocalDateTime timestamp) {
        this.type = Objects.requireNonNull(type, "Transaction type cannot be null.");
        this.symbol = validateSymbol(symbol);
        this.quantity = validateQuantity(quantity);
        this.pricePerShare = validateAndRoundMoney(pricePerShare, "Price per share");
        this.totalAmount = validateAndRoundMoney(totalAmount, "Total amount");
        this.timestamp = Objects.requireNonNull(timestamp, "Transaction timestamp cannot be null.");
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
        return pricePerShare.doubleValue();
    }

    public double getTotalAmount() {
        return totalAmount.doubleValue();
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
                + pricePerShare.toPlainString() + "|" + totalAmount.toPlainString()
                + "|" + getFormattedTimestamp();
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
        String[] parts = line.split("\\|", -1);
        if (parts.length != 6) {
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
        } catch (RuntimeException e) {
            return null;
        }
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

    private static int validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Transaction quantity must be positive.");
        }
        return quantity;
    }

    private static BigDecimal validateAndRoundMoney(double amount, String fieldName) {
        if (!Double.isFinite(amount) || amount <= 0.0) {
            throw new IllegalArgumentException(fieldName + " must be a positive finite value.");
        }
        BigDecimal rounded = BigDecimal.valueOf(amount).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        if (rounded.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(fieldName + " must be at least 0.01.");
        }
        return rounded;
    }
}
