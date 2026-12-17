package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the simulated trader with a cash balance, portfolio, and transaction history.
 */
public class User {

    /** Starting virtual balance in INR. */
    public static final double INITIAL_BALANCE = 100_000.0;

    private static final int MONEY_SCALE = 2;
    private static final BigDecimal MIN_SHARE_PRICE = new BigDecimal("0.01");

    private final String name;
    private BigDecimal balance;
    private final Portfolio portfolio;
    private final List<Transaction> transactions;

    /**
     * Creates a new user with the default starting balance and empty portfolio.
     *
     * @param name display name of the trader
     */
    public User(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Trader name cannot be null or blank.");
        }
        this.name = name.trim();
        this.balance = toMoney(INITIAL_BALANCE);
        this.portfolio = new Portfolio();
        this.transactions = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBalanceDecimal() {
        return balance;
    }

    public double getBalance() {
        return balance.doubleValue();
    }

    public void setBalance(double balance) {
        if (!Double.isFinite(balance) || balance < 0.0) {
            throw new IllegalArgumentException("Balance must be a non-negative finite value.");
        }
        this.balance = toMoney(balance);
    }

    public void setBalanceDecimal(BigDecimal balance) {
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance must be non-negative.");
        }
        this.balance = balance.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /**
     * Returns the most recent transactions first (newest at index 0).
     */
    public List<Transaction> getRecentTransactions() {
        List<Transaction> recent = new ArrayList<>(transactions);
        Collections.reverse(recent);
        return recent;
    }

    /**
     * Resets the trading account to the initial balance with empty holdings and history.
     */
    public void resetTradingAccount() {
        setBalance(INITIAL_BALANCE);
        portfolio.clear();
        transactions.clear();
    }

    /**
     * Attempts to buy shares of the given stock.
     *
     * @param stock    stock to purchase
     * @param quantity number of shares
     * @return true if the buy succeeded, false if funds are insufficient or inputs invalid
     */
    public boolean buyStock(Stock stock, int quantity) {
        if (!isValidTradeInput(stock, quantity)) {
            return false;
        }

        String symbol = stock.getSymbol().trim();
        BigDecimal unitPrice = toMoney(stock.getCurrentPrice());
        BigDecimal totalCost = unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        if (totalCost.compareTo(balance) > 0) {
            return false;
        }

        int currentQty = portfolio.getQuantity(symbol);
        if ((long) currentQty + quantity > Integer.MAX_VALUE) {
            return false;
        }

        BigDecimal newBalance = balance.subtract(totalCost).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        Transaction transaction = new Transaction(
                Transaction.Type.BUY,
                symbol,
                quantity,
                unitPrice.doubleValue()
        );

        portfolio.addSharesDecimal(symbol, quantity, unitPrice);
        this.balance = newBalance;
        transactions.add(transaction);
        return true;
    }

    /**
     * Attempts to sell shares of the given stock.
     *
     * @param stock    stock to sell
     * @param quantity number of shares
     * @return true if the sell succeeded, false if holdings are insufficient or inputs invalid
     */
    public boolean sellStock(Stock stock, int quantity) {
        if (!isValidTradeInput(stock, quantity)) {
            return false;
        }

        String symbol = stock.getSymbol().trim();
        if (portfolio.getQuantity(symbol) < quantity) {
            return false;
        }

        BigDecimal unitPrice = toMoney(stock.getCurrentPrice());
        BigDecimal proceeds = unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        BigDecimal newBalance = balance.add(proceeds).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        Transaction transaction = new Transaction(
                Transaction.Type.SELL,
                symbol,
                quantity,
                unitPrice.doubleValue()
        );

        if (!portfolio.removeShares(symbol, quantity)) {
            return false;
        }

        this.balance = newBalance;
        transactions.add(transaction);
        return true;
    }

    /**
     * Adds a previously persisted transaction without modifying balance or portfolio.
     * Used when loading history from file.
     */
    public void addLoadedTransaction(Transaction transaction) {
        if (transaction != null) {
            transactions.add(transaction);
        }
    }

    /**
     * Clears transaction history (used before reloading from file).
     */
    public void clearTransactions() {
        transactions.clear();
    }

    private static boolean isValidTradeInput(Stock stock, int quantity) {
        if (stock == null || quantity <= 0) {
            return false;
        }
        String symbol = stock.getSymbol();
        if (symbol == null || symbol.isBlank()) {
            return false;
        }
        double price = stock.getCurrentPrice();
        if (!Double.isFinite(price)) {
            return false;
        }
        return BigDecimal.valueOf(price).compareTo(MIN_SHARE_PRICE) >= 0;
    }

    private static BigDecimal toMoney(double amount) {
        return BigDecimal.valueOf(amount).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
