package com.javapbl.model;

/**
 * Model: An investment enriched with live market data.
 *
 * Wraps a base {@link Investment} (from DB) and adds:
 *  - Current price (from API)
 *  - Current portfolio value
 *  - Profit / Loss (absolute and %)
 *  - 24-hour price change (%)
 *
 * When API data is unavailable, falls back to purchase price.
 */
public class LiveInvestment {

    private final Investment investment;  // Base data from database
    private double currentPrice;          // Live price per unit (INR)
    private double currentValue;          // currentPrice × quantity
    private double profitLoss;            // currentValue − invested amount
    private double profitLossPercent;     // profitLoss / invested × 100
    private double change24hPercent;      // 24-hour % change
    private boolean liveDataAvailable;    // true if API call succeeded

    /**
     * Creates a LiveInvestment with fallback values (uses purchase price).
     * Call {@link #applyLivePrice} to update with real market data.
     */
    public LiveInvestment(Investment investment) {
        this.investment        = investment;
        this.currentPrice      = investment.getPurchasePrice();
        this.currentValue      = investment.getAmount(); // start at invested value
        this.profitLoss        = 0;
        this.profitLossPercent = 0;
        this.change24hPercent  = 0;
        this.liveDataAvailable = false;
    }

    /**
     * Applies a live market price and recomputes all derived values.
     *
     * @param currentPrice Live price per unit (INR)
     * @param change24h    24-hour percentage change (e.g. -2.5 = -2.5%)
     */
    public void applyLivePrice(double currentPrice, double change24h) {
        this.currentPrice      = currentPrice;
        this.currentValue      = currentPrice * investment.getQuantity();
        this.profitLoss        = this.currentValue - investment.getAmount();
        this.profitLossPercent = investment.getAmount() > 0
            ? (this.profitLoss / investment.getAmount()) * 100
            : 0;
        this.change24hPercent  = change24h;
        this.liveDataAvailable = true;
    }

    // ── Getters ────────────────────────────────────────────────────────────────
    public Investment getInvestment()    { return investment; }
    public double  getCurrentPrice()     { return currentPrice; }
    public double  getCurrentValue()     { return currentValue; }
    public double  getProfitLoss()       { return profitLoss; }
    public double  getProfitLossPercent(){ return profitLossPercent; }
    public double  getChange24hPercent() { return change24hPercent; }
    public boolean isLiveDataAvailable() { return liveDataAvailable; }
}
