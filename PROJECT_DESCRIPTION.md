# Application for Financial Risk Modeling

**FinRisk Pro** is a modern, lightweight desktop application built using Java and JavaFX. It is designed to model and aggregate financial data, providing users with a comprehensive view of their portfolio's live market standing, macroeconomic indicators, real-time financial news, and a customized risk profile based on their holdings and the broader market conditions.

---

## 🏛️ Project Architecture

The project adheres to the **Model-View-Controller (MVC)** design pattern, ensuring a clean separation of concerns:

- **Model (`com.javapbl.model`)**: Contains plain Java objects (`User`, `Investment`, `LiveInvestment`, `RiskResult`) representing the core business entities.
- **View (`com.javapbl.ui`)**: Contains the JavaFX screens (`MainApp`, `DashboardScreen`, `RiskAnalyzerScreen`, `MarketsScreen`, `NewsScreen`). It handles the user interface and interactions.
- **Controller (`com.javapbl.controller`)**: Acts as the bridge between the View, the Data Access layer, and the Business Logic (Service) layer.
- **Service (`com.javapbl.service`, `com.javapbl.api`)**: Contains business logic (`RiskCalculator`) and API integrations for fetching external market data.
- **Data Access (`com.javapbl.db`)**: Manages the local SQLite database connections, schema creation, data seeding, and CRUD operations.

---

## 💾 Data Storage

We have moved away from hardcoded, pre-defined Java lists. All user and investment data is now stored persistently across application sessions using an embedded database.

- **Database Engine**: **SQLite** (via `sqlite-jdbc` driver)
- **Database File**: `finrisk.db` (automatically generated in the project root directory during the first launch)
- **Tables**:
  - `users`: Stores user profiles including names, annual income, credit scores, and outstanding loan amounts.
  - `investments`: Stores the portfolio assets belonging to users, including asset type, purchase price, quantity, and the specific API symbols used to fetch live data.
- **Seeding**: The `DatabaseSeeder` class automatically populates the SQLite database with realistic sample portfolios if no data is found upon initial launch.

---

## 🌐 Live Data & API Integrations

A core feature of the application is the ability to track real-time financial data rather than relying on static purchase values. All network requests are handled asynchronously on background threads (`Task`) to prevent the UI from freezing.

### 1. Cryptocurrencies
- **Source**: **[CoinGecko API](https://www.coingecko.com/en/api)** (Free Tier, No API Key Required)
- **Endpoint**: `/api/v3/simple/price`
- **Usage**: Fetches live INR prices and 24-hour percentage changes for coins like Bitcoin (`bitcoin`) and Ethereum (`ethereum`).
- **Implementation**: `com.javapbl.api.CryptoApiService`

### 2. Stocks, Indices, and Commodities
- **Source**: **[Yahoo Finance API](https://finance.yahoo.com/)** (Unofficial public chart endpoint, No API Key Required)
- **Endpoint**: `/v8/finance/chart/{symbol}`
- **Usage**:
  - **Indian Equities**: Fetches live prices for stocks (e.g., Reliance Industries `RELIANCE.NS`).
  - **Market Indices**: Tracks major market movers like Nifty 50 (`^NSEI`) and BSE Sensex (`^BSESN`).
  - **Market Volatility**: Tracks the India VIX (`^INDIAVIX`), functioning as the "fear gauge."
  - **Currency**: Monitors the USD/INR exchange rate (`USDINR=X`).
  - **Gold**: Fetches global gold futures (`GC=F`) in USD/troy oz, which is mathematically converted inside the app to INR/gram using the live USD/INR exchange rate.
- **Implementation**: `com.javapbl.api.StockApiService` and `com.javapbl.api.MacroDataService`

### 3. Financial News
- **Source**: **RSS Feeds**
- **Usage**: Fetches the latest live market headlines to keep the user informed.
- **Providers Configured**:
  - The Economic Times (Markets)
  - Moneycontrol (Market Reports)
  - Yahoo Finance (India context)
- **Implementation**: The `com.javapbl.api.NewsApiService` uses Java's native `javax.xml.parsers` to read and parse the public XML feeds.

---

## 🧮 Risk Calculation Logic

The **Risk Analyzer Module** computes a customized Risk Score (0–100) using a specific formula:

**Formula Elements:**
1. **Debt-to-Income Factor (DTI) - 30% weight**: `(Loan Amount / Annual Income) * 30`
2. **Credit Score Factor - 40% weight**: Normalizes CIBIL score (300-900) into a 0-100 penalty scale, where lower scores yield higher risk points.
3. **Market Volatility Factor - 20% weight**: Uses the live **India VIX** (if available) converted to a 0.0–1.0 multiplier. If the VIX is high (e.g., above 25), the market is considered highly volatile, adding up to 20 points of risk.
4. **Base Risk - 10 points fixed**: Accounts for unavoidable systemic risks.

**Risk Categories:**
- **Low Risk**: 0–39 points (Advises expanding equity exposure)
- **Moderate Risk**: 40–69 points (Advises balancing and debt reduction)
- **High Risk**: 70–100 points (Advises defensive positioning, aggressive debt payoff)

---

## 🚀 How to Run the Application

The project is built entirely without external build tools like Maven or Gradle to keep it simple for PBL evaluations. 

Instead, custom Windows Batch (`.bat`) scripts are provided:

1. **Compilation**: Run `compile.bat`. This automatically links the JavaFX SDK, the SQLite JDBC driver, and the JSON parser (`org.json`), compiling all `.java` files into the `out/classes` folder.
2. **Execution**: Run `run.bat`. This targets the compiled `com.javapbl.Main` class and launches the application window.
