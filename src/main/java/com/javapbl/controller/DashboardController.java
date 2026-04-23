package com.javapbl.controller;

import com.javapbl.api.MarketDataService;
import com.javapbl.db.InvestmentRepository;
import com.javapbl.db.UserRepository;
import com.javapbl.model.*;
import com.javapbl.service.RiskCalculator;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Controller: Bridges the DB + API layers with the Dashboard UI.
 *
 * All DB reads are fast (synchronous).
 * Live market data methods ({@link #getLiveInvestments}, {@link #fetchMarketVolatility})
 * make network calls and MUST be called from a background thread (not the FX UI thread).
 */
public class DashboardController {

    private final UserRepository       userRepo   = new UserRepository();
    private final InvestmentRepository investRepo = new InvestmentRepository();
    private final MarketDataService    marketData = new MarketDataService();

    // ── DB reads (fast/synchronous) ───────────────────────────────────────────

    /** Returns the first user from the DB (default portfolio owner). */
    public User getDefaultUser() {
        try {
            User u = userRepo.findFirst();
            return u != null ? u : new User("No Data", 0, 300, 0);
        } catch (SQLException e) {
            System.err.println("[DashboardCtrl] User fetch error: " + e.getMessage());
            return new User("Error", 0, 300, 0);
        }
    }

    /** Returns all investments for the default user from the DB. */
    public List<Investment> getInvestments() {
        try {
            User u = getDefaultUser();
            if (u.getId() < 0) return Collections.emptyList();
            return investRepo.findByUserId(u.getId());
        } catch (SQLException e) {
            System.err.println("[DashboardCtrl] Investments fetch error: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // ── API calls (slow/async — run on background thread) ────────────────────

    /**
     * Fetches live market prices for all investments.
     * Blocking — always call from a background thread.
     */
    public List<LiveInvestment> getLiveInvestments() {
        List<Investment> base = getInvestments();
        return marketData.enrichWithLiveData(base);
    }

    /**
     * Fetches India VIX and returns normalised volatility [0.0–1.0].
     * Blocking — always call from a background thread.
     */
    public double fetchMarketVolatility() {
        return marketData.fetchMarketVolatility();
    }

    // ── Risk computation ──────────────────────────────────────────────────────

    /**
     * Computes risk for the default user using the given volatility reading.
     *
     * @param volatility market volatility [0.0–1.0] (from VIX or fallback)
     */
    public RiskResult getDefaultRiskResult(double volatility) {
        User u = getDefaultUser();
        return RiskCalculator.calculate(u.getIncome(), u.getLoanAmount(),
                                        u.getCreditScore(), volatility);
    }

    // ── Aggregation helpers ───────────────────────────────────────────────────

    /** Sums the current (live) value across all live investments. */
    public double getTotalCurrentValue(List<LiveInvestment> live) {
        return live.stream().mapToDouble(LiveInvestment::getCurrentValue).sum();
    }

    /** Sums the original invested amounts across all live investments. */
    public double getTotalInvested(List<LiveInvestment> live) {
        return live.stream().mapToDouble(l -> l.getInvestment().getAmount()).sum();
    }
}
