package controller;

import model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldRejectInvalidSavedBalanceWithoutResettingUser() throws IOException {
        Files.writeString(tempDir.resolve("portfolio.txt"),
                "not-a-number\nAAPL|2|100.00\n", StandardCharsets.UTF_8);

        FileManager fileManager = new FileManager(tempDir);
        User user = new User("Tester");
        user.setBalance(50_000.00);

        IOException ex = assertThrows(IOException.class, () -> fileManager.loadPortfolio(user));
        assertTrue(ex.getMessage().contains("Invalid saved balance"));
        assertEquals(50_000.00, user.getBalance());
        assertTrue(user.getPortfolio().isEmpty());
    }

    @Test
    void shouldAvoidPartiallyApplyingMalformedPortfolioData() throws IOException {
        Files.writeString(tempDir.resolve("portfolio.txt"),
                "42000.00\nAAPL|2|150.00\nBAD_LINE\n", StandardCharsets.UTF_8);

        FileManager fileManager = new FileManager(tempDir);
        User user = new User("Tester");
        user.setBalance(75_000.00);
        user.getPortfolio().setHolding("MSFT", 4, 300.00);

        assertThrows(IOException.class, () -> fileManager.loadPortfolio(user));
        assertEquals(75_000.00, user.getBalance());
        assertEquals(4, user.getPortfolio().getQuantity("MSFT"));
        assertEquals(0, user.getPortfolio().getQuantity("AAPL"));
    }

    @Test
    void shouldLoadAndSaveValidPortfolioInIsolatedTempDir() throws IOException {
        FileManager fileManager = new FileManager(tempDir);
        User savedUser = new User("Tester");
        savedUser.setBalance(85_250.75);
        savedUser.getPortfolio().setHolding("AAPL", 3, 18097.66);

        fileManager.savePortfolio(savedUser);

        User loadedUser = new User("Tester");
        fileManager.loadPortfolio(loadedUser);

        assertEquals(85_250.75, loadedUser.getBalance());
        assertEquals(3, loadedUser.getPortfolio().getQuantity("AAPL"));
        assertEquals(18097.66, loadedUser.getPortfolio().getAveragePrice("AAPL"));
    }
}
