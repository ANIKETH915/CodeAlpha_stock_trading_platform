# TradeFlow - Stock Trading Simulator

TradeFlow is a desktop stock trading simulator built with **Java Swing**. It lets you practice buying and selling stocks in a simple virtual market, track your portfolio performance, and review your transaction history — all without real money or internet access.

The application uses an object-oriented design and stores your portfolio data in plain text files, making it lightweight, easy to understand, and ideal for academic projects.

---

## Features

- Stock Market Simulation
- Buy Stocks
- Sell Stocks
- Portfolio Management
- Profit/Loss Calculation
- Market Price Refresh
- Transaction History
- File Handling
- Java Swing GUI
- Object-Oriented Programming
- Splash Screen on Startup
- Status Bar with Market Info

---

## Technologies Used

| Technology | Purpose |
|---|---|
| **Java 17+** | Core application language |
| **Java Swing** | Desktop GUI |
| **OOP** | Modular class design |
| **Collections** | Holdings maps and transaction lists |
| **File Handling** | Persist portfolio and market data |
| **IntelliJ IDEA** | Development environment |

---

## Project Structure

```
CodeAlpha_stock_trading_platform/
├── pom.xml                           # Maven build configuration
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── Main.java             # Application entry point
│   │   │   ├── model/
│   │   │   │   ├── Stock.java        # Stock symbol, price, daily change
│   │   │   │   ├── Portfolio.java    # Holdings and average buy prices
│   │   │   │   ├── Transaction.java  # Buy/Sell transaction record
│   │   │   │   └── User.java         # Balance, portfolio, trade actions
│   │   │   ├── controller/
│   │   │   │   ├── StockMarket.java  # Market list and price refresh
│   │   │   │   └── FileManager.java  # Load/save text files
│   │   │   └── view/
│   │   │       ├── SplashScreen.java # Startup splash screen
│   │   │       └── Dashboard.java    # Main trading UI
│   │   └── resources/                # Application resources
│   └── test/
│       └── java/
│           └── model/
│               └── UserTest.java     # JUnit 5 unit tests
├── data/
│   ├── stocks.txt
│   ├── portfolio.txt
│   └── transactions.txt
├── target/
│   └── TradeFlow.jar                 # Newly generated Maven executable JAR
├── TradeFlow.jar                     # Legacy root executable JAR
├── screenshots/                      # README images
└── README.md
```

### Class Responsibilities

| Class | Role |
|---|---|
| `Stock` | Represents one listed company and its live price |
| `Portfolio` | Tracks owned shares and invested amount |
| `Transaction` | Stores a single buy or sell event |
| `User` | Manages cash balance and trade operations |
| `StockMarket` | Holds the predefined market and refreshes prices |
| `FileManager` | Reads and writes `data/*.txt` files |
| `Dashboard` | Swing UI for trading and portfolio views |
| `SplashScreen` | Brief branded loading screen |
| `Main` | Starts the application |

---

## How It Works

### Market Watch
The dashboard shows five predefined stocks — Apple, Tesla, Google, Microsoft, and Amazon — in a table with symbol, company name, current price, and daily percentage change.

### Buying Stocks
Select a stock, enter a quantity, and click **Buy**. The cost is deducted from your virtual balance (starting at ₹100,000), and the shares are added to your portfolio.

### Selling Stocks
Select a stock you own, enter a quantity, and click **Sell**. Proceeds are added back to your balance, and holdings are updated.

### Portfolio
The holdings table shows quantity owned, average buy price, current market price, and profit/loss for each stock.

### Profit/Loss
Profit/Loss is calculated as:

```
Current Portfolio Value − Invested Amount
```

Values are highlighted in green (profit), red (loss), or black (zero).

### Transaction History
Every buy and sell is recorded with type, symbol, quantity, price, total amount, and timestamp. The latest transaction appears at the top.

### Refresh Prices
Click **Refresh Prices** to randomly update market prices (simulated movement). Portfolio value and profit/loss recalculate automatically.

### Data Persistence
All data is saved to text files under the `data/` folder:

- `stocks.txt` — market prices
- `portfolio.txt` — balance and holdings
- `transactions.txt` — trade history

When running the JAR, the `data` folder is created next to `TradeFlow.jar` on first launch.

---

## Installation

### Option 1 — Build and Run with Maven / IntelliJ IDEA

1. Clone the repository:
   ```bash
   git clone https://github.com/ANIKETH915/CodeAlpha_stock_trading_platform.git
   ```
2. Build and run unit tests with Maven:
   ```bash
   mvn clean verify
   ```
3. Or open the project in **IntelliJ IDEA** by importing `pom.xml` (with `src/main/java` as the source root and `src/test/java` as the test source root) and run `Main.java`.

### Option 2 — Run the Executable JAR

1. Build the Maven JAR with `mvn clean verify` to generate `target/TradeFlow.jar` (the newly generated Maven build):
   ```bash
   java -jar target/TradeFlow.jar
   ```
2. The root `TradeFlow.jar` is preserved as the legacy build:
   ```bash
   java -jar TradeFlow.jar
   ```
3. Requires **Java 17+** installed on your system.

---

## Screenshots

## Dashboard

![Dashboard](screenshots/dashboard.png)

## Market Watch

![Market](screenshots/market.png)

## Portfolio

![Portfolio](screenshots/portfolio.png)

## Buy Operation

![Buy](screenshots/buy.png)

## Sell Operation

![Sell](screenshots/sell.png)

## Transactions

![Transactions](screenshots/transactions.png)

---

## Future Improvements

- Live Stock API
- User Authentication
- Database Support
- Graph Visualization

---

## Author

**Aniketh Bhat**

GitHub: [ANIKETH915](https://github.com/ANIKETH915)

---

## License

This project is created for educational / college submission purposes.
