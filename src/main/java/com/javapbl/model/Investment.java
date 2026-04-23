package com.javapbl.model;

/**
 * Model: A single investment holding in the portfolio.
 *
 * Extended from the original to include:
 *  - `id` / `userId`      — for database mapping
 *  - `symbol`             — API symbol (e.g. "RELIANCE.NS", "bitcoin")
 *  - `apiType`            — "stock", "crypto", "index", or "none"
 *  - `purchasePrice`      — price per unit at time of purchase
 *  - `quantity`           — number of units held
 *
 * Live price is NOT stored here — see {@link LiveInvestment}.
 */
public class Investment {

    private int id;              // DB primary key
    private int userId;          // FK → users.id
    private String name;         // Display name
    private String type;         // "Stocks", "Crypto", "Bonds", "Index Fund"
    private String symbol;       // API symbol (null for non-tradeable assets)
    private String apiType;      // "stock" | "crypto" | "index" | "none"
    private double amount;       // Total INR invested
    private double purchasePrice;// Price per unit at purchase (INR)
    private double quantity;     // Number of units
    private String riskLevel;    // "Low" | "Medium" | "High"

    /** Full constructor — used when loading from DB. */
    public Investment(int id, int userId, String name, String type,
                      String symbol, String apiType,
                      double amount, double purchasePrice,
                      double quantity, String riskLevel) {
        this.id            = id;
        this.userId        = userId;
        this.name          = name;
        this.type          = type;
        this.symbol        = symbol;
        this.apiType       = apiType;
        this.amount        = amount;
        this.purchasePrice = purchasePrice;
        this.quantity      = quantity;
        this.riskLevel     = riskLevel;
    }

    /** Constructor for inserting new records (id auto-assigned by DB). */
    public Investment(int userId, String name, String type,
                      String symbol, String apiType,
                      double amount, double purchasePrice,
                      double quantity, String riskLevel) {
        this(-1, userId, name, type, symbol, apiType,
             amount, purchasePrice, quantity, riskLevel);
    }

    // ── Getters ────────────────────────────────────────────────────────────────
    public int    getId()            { return id; }
    public int    getUserId()        { return userId; }
    public String getName()          { return name; }
    public String getType()          { return type; }
    public String getSymbol()        { return symbol; }
    public String getApiType()       { return apiType; }
    public double getAmount()        { return amount; }
    public double getPurchasePrice() { return purchasePrice; }
    public double getQuantity()      { return quantity; }
    public String getRiskLevel()     { return riskLevel; }

    @Override
    public String toString() {
        return String.format("Investment{name='%s', type='%s', symbol='%s', amount=%.0f}",
                name, type, symbol, amount);
    }
}
