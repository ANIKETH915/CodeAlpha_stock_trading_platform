package controller;

import model.Portfolio;
import model.Stock;
import model.Transaction;
import model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles reading and writing application data to text files.
 * Persists stocks, portfolio/balance, and transaction history.
 *
 * File formats:
 *   stocks.txt       -> SYMBOL|COMPANY|PRICE|CHANGE  (one per line)
 *   portfolio.txt    -> BALANCE on first line, then SYMBOL|QTY|AVG_PRICE
 *   transactions.txt -> TYPE|SYMBOL|QTY|PRICE|TOTAL|TIMESTAMP
 *
 * When running from a JAR, the data folder is created next to the JAR file
 * so file handling continues to work after packaging.
 */
public class FileManager {

    private static final String DATA_DIR = "data";
    private static final String STOCKS_FILE = "stocks.txt";
    private static final String PORTFOLIO_FILE = "portfolio.txt";
    private static final String TRANSACTIONS_FILE = "transactions.txt";

    private final Path dataDirectory;

    public FileManager() {
        this.dataDirectory = resolveDataDirectory();
    }

    /**
     * Resolves the writable data directory.
     * JAR mode  -> &lt;jar-folder&gt;/data
     * IDE mode  -> ./data (relative to working directory)
     */
    private static Path resolveDataDirectory() {
        try {
            URI location = FileManager.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI();
            Path codePath = Paths.get(location);
            if (Files.isRegularFile(codePath)
                    && codePath.getFileName().toString().toLowerCase().endsWith(".jar")) {
                Path jarParent = codePath.getParent();
                if (jarParent != null) {
                    return jarParent.resolve(DATA_DIR);
                }
            }
        } catch (Exception ignored) {
            // Fall through to working-directory path
        }
        return Paths.get(DATA_DIR).toAbsolutePath().normalize();
    }

    /** Returns the absolute path of the data directory (useful for diagnostics). */
    public Path getDataDirectory() {
        return dataDirectory;
    }

    /**
     * Ensures the data directory exists before any file operations.
     */
    public void ensureDataDirectory() throws IOException {
        if (!Files.exists(dataDirectory)) {
            Files.createDirectories(dataDirectory);
        }
    }

    /**
     * Creates missing data files on first launch so persistence always works.
     */
    public void ensureDataFiles(User user) throws IOException {
        ensureDataDirectory();
        if (!Files.exists(portfolioPath())) {
            savePortfolio(user);
        }
        if (!Files.exists(transactionsPath())) {
            Files.writeString(transactionsPath(), "", StandardCharsets.UTF_8);
        }
    }

    private Path stocksPath() {
        return dataDirectory.resolve(STOCKS_FILE);
    }

    private Path portfolioPath() {
        return dataDirectory.resolve(PORTFOLIO_FILE);
    }

    private Path transactionsPath() {
        return dataDirectory.resolve(TRANSACTIONS_FILE);
    }

    // -------------------------------------------------------------------------
    // Stocks
    // -------------------------------------------------------------------------

    /**
     * Loads stocks from stocks.txt. Returns an empty list if the file is missing.
     */
    public List<Stock> loadStocks() throws IOException {
        ensureDataDirectory();
        Path path = stocksPath();
        List<Stock> stocks = new ArrayList<>();

        if (!Files.exists(path)) {
            return stocks;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Stock stock = Stock.fromFileString(line.trim());
                if (stock != null) {
                    stocks.add(stock);
                }
            }
        }
        return stocks;
    }

    /**
     * Saves the current stock list to stocks.txt.
     */
    public void saveStocks(List<Stock> stocks) throws IOException {
        ensureDataDirectory();
        try (BufferedWriter writer = Files.newBufferedWriter(stocksPath(), StandardCharsets.UTF_8)) {
            for (Stock stock : stocks) {
                writer.write(stock.toFileString());
                writer.newLine();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Portfolio & balance
    // -------------------------------------------------------------------------

    /**
     * Loads the user's cash balance and portfolio holdings from portfolio.txt.
     */
    public void loadPortfolio(User user) throws IOException {
        ensureDataDirectory();
        Path path = portfolioPath();

        if (!Files.exists(path)) {
            return;
        }

        Portfolio portfolio = user.getPortfolio();
        portfolio.clear();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String balanceLine = reader.readLine();
            if (balanceLine != null && !balanceLine.isBlank()) {
                try {
                    user.setBalance(Double.parseDouble(balanceLine.trim()));
                } catch (NumberFormatException ignored) {
                    // Keep existing balance if parse fails
                }
            }

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length < 3) {
                    continue;
                }
                try {
                    String symbol = parts[0].trim();
                    int qty = Integer.parseInt(parts[1].trim());
                    double avgPrice = Double.parseDouble(parts[2].trim());
                    portfolio.setHolding(symbol, qty, avgPrice);
                } catch (NumberFormatException ignored) {
                    // Skip malformed holding lines
                }
            }
        }
    }

    /**
     * Saves the user's balance and portfolio holdings to portfolio.txt.
     */
    public void savePortfolio(User user) throws IOException {
        ensureDataDirectory();
        try (BufferedWriter writer = Files.newBufferedWriter(portfolioPath(), StandardCharsets.UTF_8)) {
            writer.write(String.valueOf(user.getBalance()));
            writer.newLine();

            Portfolio portfolio = user.getPortfolio();
            for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
                String symbol = entry.getKey();
                int qty = entry.getValue();
                double avg = portfolio.getAveragePrice(symbol);
                writer.write(symbol + "|" + qty + "|" + avg);
                writer.newLine();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Transactions
    // -------------------------------------------------------------------------

    /**
     * Loads transaction history from transactions.txt into the user object.
     */
    public void loadTransactions(User user) throws IOException {
        ensureDataDirectory();
        Path path = transactionsPath();

        user.clearTransactions();

        if (!Files.exists(path)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Transaction tx = Transaction.fromFileString(line.trim());
                if (tx != null) {
                    user.addLoadedTransaction(tx);
                }
            }
        }
    }

    /**
     * Saves the full transaction history to transactions.txt.
     */
    public void saveTransactions(User user) throws IOException {
        ensureDataDirectory();
        try (BufferedWriter writer = Files.newBufferedWriter(transactionsPath(), StandardCharsets.UTF_8)) {
            for (Transaction tx : user.getTransactions()) {
                writer.write(tx.toFileString());
                writer.newLine();
            }
        }
    }

    /**
     * Saves stocks, portfolio, and transactions in one call.
     */
    public void saveAll(StockMarket market, User user) throws IOException {
        saveStocks(market.getStocks());
        savePortfolio(user);
        saveTransactions(user);
    }

    /**
     * Loads all persisted data. Creates defaults and missing files on first launch.
     */
    public void loadAll(StockMarket market, User user) throws IOException {
        ensureDataFiles(user);

        List<Stock> stocks = loadStocks();
        if (stocks.isEmpty()) {
            market.initializeDefaultStocks();
            saveStocks(market.getStocks());
        } else {
            market.setStocks(stocks);
        }
        loadPortfolio(user);
        loadTransactions(user);
    }
}
