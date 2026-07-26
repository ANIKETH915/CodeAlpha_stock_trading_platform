package view;

import controller.FileManager;
import controller.StockMarket;
import model.Portfolio;
import model.Stock;
import model.Transaction;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Main application window (View) for TradeFlow.
 * Displays market data, portfolio summary, trade controls, and transaction history.
 * Follows an MVC-inspired layout: this class handles presentation and user input,
 * while StockMarket / User / FileManager handle business logic and persistence.
 */
public class Dashboard extends JFrame {

    // ---- Color palette ----
    private static final Color HEADER_BLUE = new Color(25, 118, 210);
    private static final Color HEADER_DARK = new Color(13, 71, 161);
    private static final Color BG_APP = new Color(245, 247, 250);
    private static final Color PANEL_WHITE = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(226, 232, 240);
    private static final Color SHADOW = new Color(15, 23, 42, 28);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color GREEN = new Color(22, 163, 74);
    private static final Color RED = new Color(220, 38, 38);
    private static final Color BUY_GREEN = new Color(22, 163, 74);
    private static final Color SELL_RED = new Color(220, 38, 38);
    private static final Color REFRESH_BLUE = new Color(37, 99, 235);
    private static final Color TABLE_HEADER_BG = new Color(241, 245, 249);
    private static final Color ROW_ALT = new Color(248, 250, 252);
    private static final Color STATUS_BG = new Color(241, 245, 249);
    private static final Color ACCENT_BALANCE = new Color(25, 118, 210);
    private static final Color ACCENT_INVESTED = new Color(79, 70, 229);
    private static final Color ACCENT_VALUE = new Color(13, 148, 136);
    private static final Color ACCENT_PL = new Color(22, 163, 74);

    // ---- Fonts ----
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_VALUE = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_CARD_TITLE = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_STATUS = new Font("Segoe UI", Font.PLAIN, 12);

    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat PCT_FMT = new DecimalFormat("+0.00%;-0.00%");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm:ss a");

    // ---- Model / Controller ----
    private final User user;
    private final StockMarket market;
    private final FileManager fileManager;

    // ---- UI ----
    private JLabel balanceLabel;
    private JLabel investedLabel;
    private JLabel currentValueLabel;
    private JLabel profitLossLabel;
    private JLabel holdingsHintLabel;

    private DefaultTableModel marketTableModel;
    private JTable marketTable;
    private DefaultTableModel holdingsTableModel;
    private DefaultTableModel historyTableModel;
    private JScrollPane marketScroll;

    private JTextField quantityField;

    private JLabel statusMarketLabel;
    private JLabel statusRefreshLabel;
    private JLabel statusSelectedLabel;

    private String lastRefreshTime = "—";

    public Dashboard(User user, StockMarket market, FileManager fileManager) {
        this.user = user;
        this.market = market;
        this.fileManager = fileManager;

        setTitle("TradeFlow - Stock Trading Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 760));
        setSize(1140, 820);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_APP);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                persistData();
            }
        });

        lastRefreshTime = LocalTime.now().format(TIME_FMT);
        refreshAllViews();
    }

    // =========================================================================
    // Layout
    // =========================================================================

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BLUE);
        header.setBorder(new EmptyBorder(20, 32, 20, 32));
        header.setPreferredSize(new Dimension(0, 78));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 4));
        left.setOpaque(false);

        JLabel title = new JLabel("TradeFlow");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Stock Trading Simulator");
        subtitle.setFont(FONT_SUBTITLE);
        subtitle.setForeground(new Color(187, 222, 251));

        left.add(title);
        left.add(subtitle);

        JLabel userLabel = new JLabel("Trader: " + user.getName());
        userLabel.setFont(FONT_BOLD);
        userLabel.setForeground(Color.WHITE);
        userLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(left, BorderLayout.WEST);
        header.add(userLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(BG_APP);
        content.setBorder(new EmptyBorder(22, 28, 16, 28));

        content.add(buildSummaryBar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(buildMarketSection(), BorderLayout.CENTER);
        center.add(buildBottomSection(), BorderLayout.SOUTH);

        content.add(center, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildSummaryBar() {
        JPanel bar = new JPanel(new GridLayout(1, 4, 16, 0));
        bar.setOpaque(false);

        balanceLabel = createValueLabel("₹0.00");
        investedLabel = createValueLabel("₹0.00");
        currentValueLabel = createValueLabel("₹0.00");
        profitLossLabel = createValueLabel("₹0.00");

        bar.add(createSummaryCard("Available Balance", balanceLabel, ACCENT_BALANCE,
                IconType.WALLET, "Your available cash balance for trading."));
        bar.add(createSummaryCard("Invested Amount", investedLabel, ACCENT_INVESTED,
                IconType.PORTFOLIO, "Total amount invested in current holdings."));
        bar.add(createSummaryCard("Current Value", currentValueLabel, ACCENT_VALUE,
                IconType.CHART, "Current market value of your holdings."));
        bar.add(createSummaryCard("Profit / Loss", profitLossLabel, ACCENT_PL,
                IconType.TRANSACTION, "Overall profit or loss on your portfolio."));

        return bar;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_VALUE);
        label.setForeground(TEXT_DARK);
        return label;
    }

    /**
     * Creates a rounded summary card with soft border, shadow, icon, and tooltip.
     */
    private JPanel createSummaryCard(String title, JLabel valueLabel, Color accent,
                                     IconType iconType, String tooltip) {
        RoundedCard card = new RoundedCard(12);
        card.setLayout(new BorderLayout(10, 8));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setToolTipText(tooltip);

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);

        IconBadge badge = new IconBadge(iconType, accent);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_CARD_TITLE);
        titleLabel.setForeground(TEXT_MUTED);

        top.add(badge, BorderLayout.WEST);
        top.add(titleLabel, BorderLayout.CENTER);

        // Left accent strip is painted inside RoundedCard via accent color
        card.setAccentColor(accent);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildMarketSection() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel heading = new JLabel("Market Watch");
        heading.setFont(FONT_SECTION);
        heading.setForeground(TEXT_DARK);

        RoundedButton refreshBtn = new RoundedButton("↻  Refresh Prices", REFRESH_BLUE);
        refreshBtn.setToolTipText("Randomly update all stock prices to simulate market movement.");
        refreshBtn.addActionListener(e -> onRefresh());

        topRow.add(heading, BorderLayout.WEST);
        topRow.add(refreshBtn, BorderLayout.EAST);

        String[] columns = {"Symbol", "Company", "Current Price (₹)", "Daily Change (%)"};
        marketTableModel = newDefaultModel(columns);

        marketTable = createStyledTable(marketTableModel);
        marketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        marketTable.getColumnModel().getColumn(2).setCellRenderer(new MoneyCellRenderer());
        marketTable.getColumnModel().getColumn(3).setCellRenderer(new ChangeCellRenderer());

        marketScroll = wrapTable(marketTable);
        marketScroll.setPreferredSize(new Dimension(0, 250));

        section.add(topRow, BorderLayout.NORTH);
        section.add(marketScroll, BorderLayout.CENTER);
        section.add(buildTradePanel(), BorderLayout.SOUTH);
        return section;
    }

    private JPanel buildTradePanel() {
        RoundedCard panel = new RoundedCard(10);
        panel.setLayout(new BorderLayout(16, 0));
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        left.setOpaque(false);

        JLabel qtyLabel = new JLabel("Quantity:");
        qtyLabel.setFont(FONT_BOLD);
        qtyLabel.setForeground(TEXT_DARK);

        quantityField = new JTextField(10);
        quantityField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        quantityField.setPreferredSize(new Dimension(130, 40));
        quantityField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        quantityField.setToolTipText("Enter the number of shares to buy or sell (whole numbers only).");

        holdingsHintLabel = new JLabel("Select a stock to trade");
        holdingsHintLabel.setFont(FONT_BODY);
        holdingsHintLabel.setForeground(TEXT_MUTED);

        left.add(qtyLabel);
        left.add(quantityField);
        left.add(holdingsHintLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        right.setOpaque(false);

        RoundedButton buyBtn = new RoundedButton("Buy", BUY_GREEN);
        buyBtn.setToolTipText("Buy the selected stock using your available balance.");
        buyBtn.addActionListener(e -> onBuy());

        RoundedButton sellBtn = new RoundedButton("Sell", SELL_RED);
        sellBtn.setToolTipText("Sell shares of the selected stock from your holdings.");
        sellBtn.addActionListener(e -> onSell());

        right.add(buyBtn);
        right.add(sellBtn);

        panel.add(left, BorderLayout.WEST);
        panel.add(right, BorderLayout.EAST);

        marketTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateHoldingsHint();
                updateStatusBar();
            }
        });

        return panel;
    }

    private JPanel buildBottomSection() {
        JPanel bottom = new JPanel(new GridLayout(1, 2, 20, 0));
        bottom.setOpaque(false);
        bottom.setPreferredSize(new Dimension(0, 250));
        bottom.add(buildHoldingsPanel());
        bottom.add(buildHistoryPanel());
        return bottom;
    }

    private JPanel buildHoldingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JLabel heading = new JLabel("📁  Your Holdings");
        heading.setFont(FONT_SECTION);
        heading.setForeground(TEXT_DARK);

        String[] columns = {"Symbol", "Qty", "Avg Price (₹)", "Current (₹)", "P/L (₹)"};
        holdingsTableModel = newDefaultModel(columns);

        JTable holdingsTable = createStyledTable(holdingsTableModel);
        holdingsTable.getColumnModel().getColumn(1).setCellRenderer(new CenterCellRenderer());
        holdingsTable.getColumnModel().getColumn(2).setCellRenderer(new MoneyCellRenderer());
        holdingsTable.getColumnModel().getColumn(3).setCellRenderer(new MoneyCellRenderer());
        holdingsTable.getColumnModel().getColumn(4).setCellRenderer(new ProfitLossCellRenderer());

        panel.add(heading, BorderLayout.NORTH);
        panel.add(wrapTable(holdingsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JLabel heading = new JLabel("📋  Recent Transactions");
        heading.setFont(FONT_SECTION);
        heading.setForeground(TEXT_DARK);

        String[] columns = {"Type", "Symbol", "Qty", "Price (₹)", "Total (₹)", "Date / Time"};
        historyTableModel = newDefaultModel(columns);

        JTable historyTable = createStyledTable(historyTableModel);
        historyTable.getColumnModel().getColumn(0).setCellRenderer(new TypeCellRenderer());
        historyTable.getColumnModel().getColumn(2).setCellRenderer(new CenterCellRenderer());
        historyTable.getColumnModel().getColumn(3).setCellRenderer(new MoneyCellRenderer());
        historyTable.getColumnModel().getColumn(4).setCellRenderer(new MoneyCellRenderer());

        panel.add(heading, BorderLayout.NORTH);
        panel.add(wrapTable(historyTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(STATUS_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SOFT),
                new EmptyBorder(8, 28, 8, 28)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        left.setOpaque(false);

        statusMarketLabel = statusLabel("Market Status : OPEN (Simulation)");
        statusRefreshLabel = statusLabel("Last Refresh : —");
        statusSelectedLabel = statusLabel("Selected Stock : —");

        left.add(statusMarketLabel);
        left.add(statusRefreshLabel);
        left.add(statusSelectedLabel);

        bar.add(left, BorderLayout.WEST);
        return bar;
    }

    private JLabel statusLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_STATUS);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    // =========================================================================
    // Table helpers
    // =========================================================================

    private static DefaultTableModel newDefaultModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(241, 245, 249));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);
        table.setBackground(PANEL_WHITE);
        table.setForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);
        table.setRowMargin(0);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_DARK);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        table.setDefaultRenderer(Object.class, new AlternatingRowRenderer());
        return table;
    }

    private JScrollPane wrapTable(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1, true));
        scroll.getViewport().setBackground(PANEL_WHITE);
        scroll.setWheelScrollingEnabled(true);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Soft scrollbar styling
        JScrollBar vBar = scroll.getVerticalScrollBar();
        vBar.setPreferredSize(new Dimension(10, 0));

        return scroll;
    }

    // =========================================================================
    // Actions
    // =========================================================================

    private void onRefresh() {
        market.refreshPrices();
        lastRefreshTime = LocalTime.now().format(TIME_FMT);
        refreshAllViews();
        persistData();
        animateMarketRefresh();

        JOptionPane.showMessageDialog(this,
                "Market prices updated successfully.",
                "Prices Refreshed",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /** Brief highlight flash on the market table after a price refresh. */
    private void animateMarketRefresh() {
        if (marketScroll == null) {
            return;
        }
        Color original = marketScroll.getBorder() != null
                ? BORDER_SOFT
                : BORDER_SOFT;
        marketScroll.setBorder(BorderFactory.createLineBorder(REFRESH_BLUE, 2, true));
        Timer timer = new Timer(450, e ->
                marketScroll.setBorder(BorderFactory.createLineBorder(original, 1, true)));
        timer.setRepeats(false);
        timer.start();
    }

    private void onBuy() {
        Stock stock = getSelectedStock();
        if (stock == null) {
            showError("Please select a stock from the market table before buying.");
            return;
        }

        Integer qty = parseQuantity();
        if (qty == null) {
            return;
        }

        double cost = stock.getCurrentPrice() * qty;
        if (cost > user.getBalance()) {
            showError("Insufficient balance.\nRequired: ₹" + MONEY_FMT.format(cost)
                    + "\nAvailable: ₹" + MONEY_FMT.format(user.getBalance()));
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Buy %d share(s) of %s for ₹%s?",
                        qty, stock.getCompany(), MONEY_FMT.format(cost)),
                "Confirm Buy",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (user.buyStock(stock, qty)) {
            persistData();
            refreshAllViews();
            quantityField.setText("");
            JOptionPane.showMessageDialog(this,
                    "✓ Successfully bought " + qty + " shares of " + stock.getCompany() + ".",
                    "Buy Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            showError("Unable to complete the purchase. Please check your balance and try again.");
        }
    }

    private void onSell() {
        Stock stock = getSelectedStock();
        if (stock == null) {
            showError("Please select a stock from the market table before selling.");
            return;
        }

        Integer qty = parseQuantity();
        if (qty == null) {
            return;
        }

        int owned = user.getPortfolio().getQuantity(stock.getSymbol());
        if (owned <= 0) {
            showError("You do not own any shares of " + stock.getCompany() + ".");
            return;
        }
        if (qty > owned) {
            showError("Cannot sell more shares than you own.\nYou own " + owned
                    + " share(s) of " + stock.getCompany() + ".");
            return;
        }

        double proceeds = stock.getCurrentPrice() * qty;
        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Sell %d share(s) of %s for ₹%s?",
                        qty, stock.getCompany(), MONEY_FMT.format(proceeds)),
                "Confirm Sell",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (user.sellStock(stock, qty)) {
            persistData();
            refreshAllViews();
            quantityField.setText("");
            JOptionPane.showMessageDialog(this,
                    "✓ Successfully sold " + qty + " shares of " + stock.getCompany() + ".",
                    "Sell Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            showError("Unable to complete the sale. Please check your holdings and try again.");
        }
    }

    private Stock getSelectedStock() {
        int row = marketTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String symbol = (String) marketTableModel.getValueAt(row, 0);
        return market.getStockBySymbol(symbol);
    }

    /**
     * Validates quantity input: non-empty, digits only, no decimals, > 0.
     */
    private Integer parseQuantity() {
        String text = quantityField.getText().trim();

        if (text.isEmpty()) {
            showError("Quantity cannot be empty. Please enter the number of shares.");
            return null;
        }
        if (text.contains(".") || text.contains(",")) {
            showError("Decimal values are not allowed. Please enter a whole number.");
            return null;
        }
        if (!text.matches("\\d+")) {
            showError("Invalid quantity. Please enter digits only (no letters or symbols).");
            return null;
        }

        try {
            int qty = Integer.parseInt(text);
            if (qty <= 0) {
                showError("Quantity must be greater than zero.");
                return null;
            }
            return qty;
        } catch (NumberFormatException e) {
            showError("Invalid quantity. Please enter a valid whole number.");
            return null;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    // =========================================================================
    // View refresh
    // =========================================================================

    private void refreshAllViews() {
        refreshSummary();
        refreshMarketTable();
        refreshHoldingsTable();
        refreshHistoryTable();
        updateHoldingsHint();
        updateStatusBar();
    }

    private void refreshSummary() {
        Portfolio portfolio = user.getPortfolio();
        Map<String, Double> prices = market.getPriceMap();

        double invested = portfolio.getInvestedAmount();
        double currentValue = portfolio.getCurrentValue(prices);
        double profitLoss = portfolio.getProfitLoss(prices);

        balanceLabel.setText("₹" + MONEY_FMT.format(user.getBalance()));
        investedLabel.setText("₹" + MONEY_FMT.format(invested));
        currentValueLabel.setText("₹" + MONEY_FMT.format(currentValue));

        if (Math.abs(profitLoss) < 0.005) {
            profitLossLabel.setText("₹0.00");
            profitLossLabel.setForeground(TEXT_DARK);
        } else if (profitLoss > 0) {
            profitLossLabel.setText("+₹" + MONEY_FMT.format(profitLoss));
            profitLossLabel.setForeground(GREEN);
        } else {
            profitLossLabel.setText("₹" + MONEY_FMT.format(profitLoss));
            profitLossLabel.setForeground(RED);
        }
    }

    private void refreshMarketTable() {
        int selected = marketTable.getSelectedRow();
        marketTableModel.setRowCount(0);
        for (Stock stock : market.getStocks()) {
            marketTableModel.addRow(new Object[]{
                    stock.getSymbol(),
                    stock.getCompany(),
                    stock.getCurrentPrice(),
                    stock.getDailyChangePercent() / 100.0
            });
        }
        if (selected >= 0 && selected < marketTable.getRowCount()) {
            marketTable.setRowSelectionInterval(selected, selected);
        }
    }

    private void refreshHoldingsTable() {
        holdingsTableModel.setRowCount(0);
        Portfolio portfolio = user.getPortfolio();
        Map<String, Double> prices = market.getPriceMap();

        for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
            String symbol = entry.getKey();
            int qty = entry.getValue();
            double avg = portfolio.getAveragePrice(symbol);
            double current = prices.getOrDefault(symbol, 0.0);
            double pl = (current - avg) * qty;
            holdingsTableModel.addRow(new Object[]{symbol, qty, avg, current, pl});
        }
    }

    private void refreshHistoryTable() {
        historyTableModel.setRowCount(0);
        List<Transaction> recent = user.getRecentTransactions();
        int limit = Math.min(50, recent.size());
        for (int i = 0; i < limit; i++) {
            Transaction tx = recent.get(i);
            historyTableModel.addRow(new Object[]{
                    tx.getType().name(),
                    tx.getSymbol(),
                    tx.getQuantity(),
                    tx.getPricePerShare(),
                    tx.getTotalAmount(),
                    tx.getFormattedTimestamp()
            });
        }
    }

    private void updateHoldingsHint() {
        Stock stock = getSelectedStock();
        if (stock == null) {
            holdingsHintLabel.setText("Select a stock to trade");
            holdingsHintLabel.setForeground(TEXT_MUTED);
            return;
        }
        int owned = user.getPortfolio().getQuantity(stock.getSymbol());
        holdingsHintLabel.setText(String.format(
                "Selected: %s  |  You own: %d share(s)  |  Price: ₹%s",
                stock.getCompany(), owned, MONEY_FMT.format(stock.getCurrentPrice())));
        holdingsHintLabel.setForeground(HEADER_DARK);
    }

    private void updateStatusBar() {
        statusMarketLabel.setText("Market Status : OPEN (Simulation)");
        statusRefreshLabel.setText("Last Refresh : " + lastRefreshTime);

        Stock stock = getSelectedStock();
        if (stock == null) {
            statusSelectedLabel.setText("Selected Stock : —");
        } else {
            statusSelectedLabel.setText("Selected Stock : " + stock.getCompany());
        }
    }

    private void persistData() {
        try {
            fileManager.saveAll(market, user);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save data: " + e.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // Shared renderer helpers
    // =========================================================================

    private static void applyRowBackground(Component c, JTable table, boolean isSelected, int row) {
        if (!isSelected) {
            c.setBackground(row % 2 == 0 ? PANEL_WHITE : ROW_ALT);
        }
    }

    private static class AlternatingRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            applyRowBackground(c, table, isSelected, row);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(FONT_BODY);
            setForeground(TEXT_DARK);
            setHorizontalAlignment(SwingConstants.LEFT);
            return c;
        }
    }

    private static class CenterCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            applyRowBackground(c, table, isSelected, row);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setFont(FONT_BODY);
            setForeground(TEXT_DARK);
            return c;
        }
    }

    private static class MoneyCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            if (value instanceof Number) {
                value = "₹" + MONEY_FMT.format(((Number) value).doubleValue());
            }
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            applyRowBackground(c, table, isSelected, row);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setFont(FONT_BODY);
            setForeground(TEXT_DARK);
            return c;
        }
    }

    private static class ChangeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            double pct = 0;
            if (value instanceof Number) {
                pct = ((Number) value).doubleValue();
                value = PCT_FMT.format(pct);
            }
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            applyRowBackground(c, table, isSelected, row);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setFont(FONT_BOLD);
            if (pct > 0) {
                setForeground(GREEN);
            } else if (pct < 0) {
                setForeground(RED);
            } else {
                setForeground(TEXT_DARK);
            }
            return c;
        }
    }

    private static class ProfitLossCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            double pl = 0;
            if (value instanceof Number) {
                pl = ((Number) value).doubleValue();
                if (Math.abs(pl) < 0.005) {
                    value = "₹0.00";
                } else if (pl > 0) {
                    value = "+₹" + MONEY_FMT.format(pl);
                } else {
                    value = "₹" + MONEY_FMT.format(pl);
                }
            }
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            applyRowBackground(c, table, isSelected, row);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setFont(FONT_BOLD);
            if (pl > 0) {
                setForeground(GREEN);
            } else if (pl < 0) {
                setForeground(RED);
            } else {
                setForeground(TEXT_DARK);
            }
            return c;
        }
    }

    private static class TypeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            applyRowBackground(c, table, isSelected, row);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setFont(FONT_BOLD);
            String type = value != null ? value.toString() : "";
            if ("BUY".equalsIgnoreCase(type)) {
                setForeground(BUY_GREEN);
            } else if ("SELL".equalsIgnoreCase(type)) {
                setForeground(SELL_RED);
            } else {
                setForeground(TEXT_DARK);
            }
            return c;
        }
    }

    // =========================================================================
    // Custom UI components
    // =========================================================================

    private enum IconType {
        WALLET, PORTFOLIO, CHART, TRANSACTION
    }

    /** Small painted icon badge used on dashboard cards. */
    private static class IconBadge extends JPanel {
        private final IconType type;
        private final Color color;

        IconBadge(IconType type, Color color) {
            this.type = type;
            this.color = color;
            setOpaque(false);
            setPreferredSize(new Dimension(28, 28));
            setMinimumSize(new Dimension(28, 28));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 28));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

            g2.setColor(color);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            switch (type) {
                case WALLET -> {
                    g2.drawRoundRect(cx - 7, cy - 5, 14, 10, 3, 3);
                    g2.fillRect(cx + 2, cy - 1, 5, 4);
                }
                case PORTFOLIO -> {
                    g2.drawRoundRect(cx - 7, cy - 4, 14, 10, 2, 2);
                    g2.drawRect(cx - 3, cy - 7, 6, 3);
                }
                case CHART -> {
                    g2.drawLine(cx - 6, cy + 5, cx - 6, cy - 5);
                    g2.drawLine(cx - 6, cy + 5, cx + 7, cy + 5);
                    g2.drawLine(cx - 4, cy + 2, cx - 1, cy - 2);
                    g2.drawLine(cx - 1, cy - 2, cx + 2, cy + 1);
                    g2.drawLine(cx + 2, cy + 1, cx + 5, cy - 4);
                }
                case TRANSACTION -> {
                    g2.drawLine(cx - 5, cy - 4, cx + 5, cy - 4);
                    g2.drawLine(cx - 5, cy, cx + 5, cy);
                    g2.drawLine(cx - 5, cy + 4, cx + 3, cy + 4);
                }
            }
            g2.dispose();
        }
    }

    /** White card with rounded corners, soft border, subtle shadow, and accent bar. */
    private static class RoundedCard extends JPanel {
        private final int arc;
        private Color accentColor = HEADER_BLUE;

        RoundedCard(int arc) {
            this.arc = arc;
            setOpaque(false);
            setBackground(PANEL_WHITE);
        }

        void setAccentColor(Color accentColor) {
            this.accentColor = accentColor;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Soft shadow
            g2.setColor(SHADOW);
            g2.fillRoundRect(2, 3, getWidth() - 4, getHeight() - 4, arc, arc);

            // Card body
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, arc, arc);

            // Soft border
            g2.setColor(BORDER_SOFT);
            g2.drawRoundRect(0, 0, getWidth() - 4, getHeight() - 4, arc, arc);

            // Left accent bar
            g2.setColor(accentColor);
            g2.fillRoundRect(0, 4, 4, getHeight() - 11, 3, 3);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Flat rounded button with hover state. */
    private static class RoundedButton extends JButton {
        private final Color baseColor;
        private boolean hovered;

        RoundedButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            setFont(FONT_BUTTON);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(Math.max(128, text.length() * 9 + 48), 40));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = hovered ? baseColor.darker() : baseColor;
            if (!isEnabled()) {
                fill = new Color(180, 180, 180);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
