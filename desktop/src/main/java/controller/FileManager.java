package controller;

import model.Portfolio;
import model.Stock;
import model.Transaction;
import model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Handles reading and writing application data to text files.
 * Persists stocks, portfolio/balance, and transaction history.
 *
 * File formats:
 *   stocks.txt       -> SYMBOL|COMPANY|PRICE|CHANGE  (one per line)
 *   portfolio.txt    -> BALANCE on first line, then SYMBOL|QTY|AVG_PRICE
 *   transactions.txt -> TYPE|SYMBOL|QTY|PRICE|TOTAL|TIMESTAMP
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

    public FileManager(Path dataDirectory) {
        this.dataDirectory = Objects.requireNonNull(dataDirectory, "Data directory cannot be null")
                .toAbsolutePath()
                .normalize();
    }

    /**
     * Resolves the writable data directory without silently resetting existing data
     * across single-JAR, root-directory, or multi-module launch modes.
     */
    private static Path resolveDataDirectory() {
        Path cwdData = Paths.get(DATA_DIR).toAbsolutePath().normalize();
        try {
            URI location = FileManager.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI();
            Path codePath = Paths.get(location).toAbsolutePath().normalize();
            if (Files.isRegularFile(codePath)
                    && codePath.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar")) {
                Path jarParent = codePath.getParent();
                if (jarParent != null) {
                    Path jarSiblingData = jarParent.resolve(DATA_DIR);
                    if (hasExistingDataset(jarSiblingData)) {
                        return jarSiblingData;
                    }
                    if (hasExistingDataset(cwdData)) {
                        return cwdData;
                    }
                    Path repoRootData = jarParent.getParent() != null && jarParent.getParent().getParent() != null
                            ? jarParent.getParent().getParent().resolve(DATA_DIR)
                            : null;
                    if (repoRootData != null && hasExistingDataset(repoRootData)) {
                        return repoRootData;
                    }
                    return jarSiblingData;
                }
            }
        } catch (Exception ignored) {
            // Fall through to working-directory search
        }
        if (hasExistingDataset(cwdData)) {
            return cwdData;
        }
        Path parentData = Paths.get("..", DATA_DIR).toAbsolutePath().normalize();
        if (hasExistingDataset(parentData)) {
            return parentData;
        }
        return cwdData;
    }

    private static boolean hasExistingDataset(Path dir) {
        return dir != null && Files.isDirectory(dir) && (
                Files.exists(dir.resolve(PORTFOLIO_FILE))
                        || Files.exists(dir.resolve(STOCKS_FILE))
                        || Files.exists(dir.resolve(TRANSACTIONS_FILE)));
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public void ensureDataDirectory() throws IOException {
        if (!Files.exists(dataDirectory)) {
            Files.createDirectories(dataDirectory);
        }
    }

    public void ensureDataFiles(User user) throws IOException {
        ensureDataDirectory();
        if (!Files.exists(portfolioPath())) {
            savePortfolio(user);
        }
        if (!Files.exists(transactionsPath())) {
            writeAtomically(transactionsPath(), writer -> {
                // Create an empty transactions file on initial setup.
            });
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

    public List<Stock> loadStocks() throws IOException {
        ensureDataDirectory();
        Path path = stocksPath();
        List<Stock> stocks = new ArrayList<>();

        if (!Files.exists(path)) {
            return stocks;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                Stock stock = Stock.fromFileString(trimmed);
                if (stock == null) {
                    throw new IOException("Invalid stock record in " + path
                            + " at line " + lineNumber + ": '" + trimmed + "'");
                }
                stocks.add(stock);
            }
        }
        return stocks;
    }

    public void saveStocks(List<Stock> stocks) throws IOException {
        Objects.requireNonNull(stocks, "Stocks list cannot be null.");
        writeAtomically(stocksPath(), writer -> writeStocksContent(writer, stocks));
    }

    private static void writeStocksContent(BufferedWriter writer, List<Stock> stocks) throws IOException {
        for (Stock stock : stocks) {
            if (stock == null) {
                throw new IllegalArgumentException("Stock entry cannot be null.");
            }
            writer.write(stock.toFileString());
            writer.newLine();
        }
    }

    // -------------------------------------------------------------------------
    // Portfolio & balance
    // -------------------------------------------------------------------------

    public void loadPortfolio(User user) throws IOException {
        Objects.requireNonNull(user, "User cannot be null.");
        ensureDataDirectory();
        Path path = portfolioPath();

        if (!Files.exists(path)) {
            return;
        }

        BigDecimal parsedBalance;
        Portfolio stagedPortfolio = new Portfolio();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String balanceLine = reader.readLine();
            if (balanceLine == null || balanceLine.isBlank()) {
                throw new IOException("Invalid portfolio data in " + path + ": missing saved balance.");
            }
            try {
                parsedBalance = new BigDecimal(balanceLine.trim());
            } catch (NumberFormatException e) {
                throw new IOException("Invalid saved balance in " + path + ": '" + balanceLine.trim() + "'", e);
            }
            if (parsedBalance.compareTo(BigDecimal.ZERO) < 0) {
                throw new IOException("Invalid saved balance in " + path + ": " + parsedBalance);
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length != 3) {
                    throw new IOException("Malformed holding record in " + path
                            + " at line " + lineNumber + ": '" + line + "'");
                }
                try {
                    String symbol = parts[0].trim().toUpperCase(Locale.ROOT);
                    if (stagedPortfolio.getQuantity(symbol) > 0) {
                        throw new IOException("Duplicate holding record in " + path
                                + " at line " + lineNumber + ": " + symbol);
                    }
                    int qty = Integer.parseInt(parts[1].trim());
                    if (qty <= 0) {
                        throw new IOException("Invalid holding quantity in " + path
                                + " at line " + lineNumber + ": " + qty);
                    }
                    BigDecimal avgPrice = new BigDecimal(parts[2].trim());
                    stagedPortfolio.setHolding(symbol, qty, avgPrice);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid holding record in " + path
                            + " at line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
        }

        user.setBalanceDecimal(parsedBalance);
        Portfolio portfolio = user.getPortfolio();
        portfolio.clear();
        for (Map.Entry<String, Integer> entry : stagedPortfolio.getHoldings().entrySet()) {
            String symbol = entry.getKey();
            portfolio.setHolding(symbol, entry.getValue(), stagedPortfolio.getAveragePriceDecimal(symbol));
        }
    }

    public void savePortfolio(User user) throws IOException {
        Objects.requireNonNull(user, "User cannot be null.");
        writeAtomically(portfolioPath(), writer -> writePortfolioContent(writer, user));
    }

    private static void writePortfolioContent(BufferedWriter writer, User user) throws IOException {
        writer.write(user.getBalanceDecimal().toPlainString());
        writer.newLine();

        Portfolio portfolio = user.getPortfolio();
        for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
            String symbol = entry.getKey();
            int qty = entry.getValue();
            BigDecimal avg = portfolio.getAveragePriceDecimal(symbol);
            writer.write(symbol + "|" + qty + "|" + avg.toPlainString());
            writer.newLine();
        }
    }

    // -------------------------------------------------------------------------
    // Transactions
    // -------------------------------------------------------------------------

    public void loadTransactions(User user) throws IOException {
        Objects.requireNonNull(user, "User cannot be null.");
        ensureDataDirectory();
        Path path = transactionsPath();

        if (!Files.exists(path)) {
            user.clearTransactions();
            return;
        }

        List<Transaction> loaded = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                Transaction tx = Transaction.fromFileString(trimmed);
                if (tx == null) {
                    throw new IOException("Invalid transaction record in " + path
                            + " at line " + lineNumber + ": '" + trimmed + "'");
                }
                loaded.add(tx);
            }
        }

        user.clearTransactions();
        for (Transaction tx : loaded) {
            user.addLoadedTransaction(tx);
        }
    }

    public void saveTransactions(User user) throws IOException {
        Objects.requireNonNull(user, "User cannot be null.");
        writeAtomically(transactionsPath(), writer -> writeTransactionsContent(writer, user));
    }

    private static void writeTransactionsContent(BufferedWriter writer, User user) throws IOException {
        for (Transaction tx : user.getTransactions()) {
            if (tx == null) {
                throw new IllegalArgumentException("Transaction entry cannot be null.");
            }
            writer.write(tx.toFileString());
            writer.newLine();
        }
    }

    /**
     * Stages all three files before replacement and rolls back replaced targets on failure
     * so an interrupted save does not leave stocks, portfolio, and transactions inconsistent.
     */
    public void saveAll(StockMarket market, User user) throws IOException {
        Objects.requireNonNull(market, "StockMarket cannot be null.");
        Objects.requireNonNull(user, "User cannot be null.");
        ensureDataDirectory();

        Path[] targets = {stocksPath(), portfolioPath(), transactionsPath()};
        Path[] staged = new Path[3];
        byte[][] previous = new byte[3][];
        boolean[] existed = new boolean[3];
        int replacedCount = 0;

        try {
            staged[0] = stageTempFile(targets[0], writer -> writeStocksContent(writer, market.getStocks()));
            staged[1] = stageTempFile(targets[1], writer -> writePortfolioContent(writer, user));
            staged[2] = stageTempFile(targets[2], writer -> writeTransactionsContent(writer, user));

            for (int i = 0; i < targets.length; i++) {
                if (Files.exists(targets[i])) {
                    existed[i] = true;
                    previous[i] = Files.readAllBytes(targets[i]);
                }
            }

            for (int i = 0; i < targets.length; i++) {
                moveReplacingTarget(staged[i], targets[i]);
                replacedCount++;
            }
        } catch (IOException | RuntimeException failure) {
            for (int i = replacedCount - 1; i >= 0; i--) {
                try {
                    if (existed[i] && previous[i] != null) {
                        Path restoreTmp = Files.createTempFile(dataDirectory,
                                targets[i].getFileName().toString() + ".restore.", ".tmp");
                        try {
                            Files.write(restoreTmp, previous[i]);
                            moveReplacingTarget(restoreTmp, targets[i]);
                        } finally {
                            deleteQuietly(restoreTmp);
                        }
                    } else {
                        Files.deleteIfExists(targets[i]);
                    }
                } catch (IOException ignored) {
                    // Best-effort rollback
                }
            }
            if (failure instanceof IOException io) {
                throw io;
            }
            throw new IOException("Failed to save simulator data: " + failure.getMessage(), failure);
        } finally {
            for (Path tmp : staged) {
                if (tmp != null) {
                    deleteQuietly(tmp);
                }
            }
        }
    }

    public void loadAll(StockMarket market, User user) throws IOException {
        Objects.requireNonNull(market, "StockMarket cannot be null.");
        Objects.requireNonNull(user, "User cannot be null.");

        List<Stock> stocks = loadStocks();
        loadPortfolio(user);
        loadTransactions(user);
        ensureDataFiles(user);

        if (stocks.isEmpty()) {
            market.initializeDefaultStocks();
            saveStocks(market.getStocks());
        } else {
            market.setStocks(stocks);
        }
    }

    @FunctionalInterface
    private interface WriterTask {
        void write(BufferedWriter writer) throws IOException;
    }

    private Path stageTempFile(Path targetPath, WriterTask writerTask) throws IOException {
        ensureDataDirectory();
        Path parent = targetPath.getParent();
        if (parent == null) {
            parent = dataDirectory;
        }
        Path tempFile = Files.createTempFile(parent, targetPath.getFileName().toString() + ".", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                writerTask.write(writer);
            }
            return tempFile;
        } catch (IOException | RuntimeException failure) {
            deleteQuietly(tempFile);
            throw failure;
        }
    }

    private void writeAtomically(Path targetPath, WriterTask writerTask) throws IOException {
        Path tempFile = stageTempFile(targetPath, writerTask);
        try {
            moveReplacingTarget(tempFile, targetPath);
        } finally {
            deleteQuietly(tempFile);
        }
    }

    private static void moveReplacingTarget(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Best-effort cleanup so primary failure is not masked
        }
    }
}
