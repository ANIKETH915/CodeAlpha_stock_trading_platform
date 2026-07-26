package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the simulated trader with a cash balance, portfolio, and transaction history.
 */
public class User {

    /** Starting virtual balance in INR. */
    public static final double INITIAL_BALANCE = 100_000.0;

    private final String name;
    private double balance;
    private final Portfolio portfolio;
    private final List<Transaction> transactions;

    /**
     * Creates a new user with the default starting balance and empty portfolio.
     *
     * @param name display name of the trader
     */
    public User(String name) {
        this.name = name;
        this.balance = INITIAL_BALANCE;
        this.portfolio = new Portfolio();
        this.transactions = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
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
     * Attempts to buy shares of the given stock.
     *
     * @param stock    stock to purchase
     * @param quantity number of shares
     * @return true if the buy succeeded, false if funds are insufficient or quantity invalid
     */
    public boolean buyStock(Stock stock, int quantity) {
        if (stock == null || quantity <= 0) {
            return false;
        }
        double totalCost = stock.getCurrentPrice() * quantity;
        if (totalCost > balance) {
            return false;
        }

        balance -= totalCost;
        portfolio.addShares(stock.getSymbol(), quantity, stock.getCurrentPrice());
        transactions.add(new Transaction(
                Transaction.Type.BUY,
                stock.getSymbol(),
                quantity,
                stock.getCurrentPrice()
        ));
        return true;
    }

    /**
     * Attempts to sell shares of the given stock.
     *
     * @param stock    stock to sell
     * @param quantity number of shares
     * @return true if the sell succeeded, false if holdings are insufficient or quantity invalid
     */
    public boolean sellStock(Stock stock, int quantity) {
        if (stock == null || quantity <= 0) {
            return false;
        }
        if (!portfolio.removeShares(stock.getSymbol(), quantity)) {
            return false;
        }

        double proceeds = stock.getCurrentPrice() * quantity;
        balance += proceeds;
        transactions.add(new Transaction(
                Transaction.Type.SELL,
                stock.getSymbol(),
                quantity,
                stock.getCurrentPrice()
        ));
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
}
