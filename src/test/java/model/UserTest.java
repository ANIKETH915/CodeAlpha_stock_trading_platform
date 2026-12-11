package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private static final double DELTA = 0.000001;

    private User user;
    private Stock stock;

    @BeforeEach
    void setUp() {
        user = new User("Test Trader");
        stock = new Stock("TEST", "Test Company", 500.00, 0.0);
    }

    @Test
    void shouldInitializeDefaultBalance() {
        assertEquals(100_000.00, user.getBalance(), DELTA);
        assertTrue(user.getPortfolio().isEmpty());
        assertTrue(user.getTransactions().isEmpty());
    }

    @Test
    void shouldBuySharesSuccessfully() {
        assertTrue(user.buyStock(stock, 10));

        assertEquals(95_000.00, user.getBalance(), DELTA);
        assertEquals(10, user.getPortfolio().getQuantity("TEST"));
        assertEquals(500.00,
                user.getPortfolio().getAveragePrice("TEST"), DELTA);
        assertEquals(1, user.getTransactions().size());
    }

    @Test
    void shouldRejectBuyWithInsufficientBalance() {
        assertFalse(user.buyStock(stock, 201));

        assertEquals(100_000.00, user.getBalance(), DELTA);
        assertTrue(user.getPortfolio().isEmpty());
        assertTrue(user.getTransactions().isEmpty());
    }

    @Test
    void shouldRejectInvalidBuyQuantity() {
        assertFalse(user.buyStock(stock, 0));
        assertFalse(user.buyStock(stock, -5));
        assertFalse(user.buyStock(null, 1));

        assertEquals(100_000.00, user.getBalance(), DELTA);
        assertTrue(user.getTransactions().isEmpty());
    }

    @Test
    void shouldSellSharesSuccessfully() {
        assertTrue(user.buyStock(stock, 10));

        stock.setCurrentPrice(600.00);

        assertTrue(user.sellStock(stock, 5));

        assertEquals(98_000.00, user.getBalance(), DELTA);
        assertEquals(5, user.getPortfolio().getQuantity("TEST"));
        assertEquals(2, user.getTransactions().size());
    }

    @Test
    void shouldRejectSellingMoreThanOwned() {
        assertTrue(user.buyStock(stock, 5));
        assertFalse(user.sellStock(stock, 6));

        assertEquals(97_500.00, user.getBalance(), DELTA);
        assertEquals(5, user.getPortfolio().getQuantity("TEST"));
        assertEquals(1, user.getTransactions().size());
    }

    @Test
    void shouldRejectInvalidSellQuantity() {
        assertTrue(user.buyStock(stock, 5));

        assertFalse(user.sellStock(stock, 0));
        assertFalse(user.sellStock(stock, -1));
        assertFalse(user.sellStock(null, 1));

        assertEquals(5, user.getPortfolio().getQuantity("TEST"));
        assertEquals(97_500.00, user.getBalance(), DELTA);
    }

    @Test
    void shouldCalculateWeightedAveragePrice() {
        assertTrue(user.buyStock(stock, 10));

        stock.setCurrentPrice(700.00);

        assertTrue(user.buyStock(stock, 10));

        assertEquals(20, user.getPortfolio().getQuantity("TEST"));
        assertEquals(600.00,
                user.getPortfolio().getAveragePrice("TEST"), DELTA);
        assertEquals(12_000.00,
                user.getPortfolio().getInvestedAmount(), DELTA);
    }

    @Test
    void shouldCalculatePortfolioProfit() {
        assertTrue(user.buyStock(stock, 10));

        Map<String, Double> marketPrices = Map.of("TEST", 650.00);

        Portfolio portfolio = user.getPortfolio();

        assertEquals(5_000.00, portfolio.getInvestedAmount(), DELTA);
        assertEquals(6_500.00,
                portfolio.getCurrentValue(marketPrices), DELTA);
        assertEquals(1_500.00,
                portfolio.getProfitLoss(marketPrices), DELTA);
    }

    @Test
    void shouldRemoveHoldingAfterSellingAllShares() {
        assertTrue(user.buyStock(stock, 10));
        assertTrue(user.sellStock(stock, 10));

        assertTrue(user.getPortfolio().isEmpty());
        assertEquals(100_000.00, user.getBalance(), DELTA);
        assertEquals(2, user.getTransactions().size());
    }
}
