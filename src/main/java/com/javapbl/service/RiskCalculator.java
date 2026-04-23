package com.javapbl.service;

import com.javapbl.model.RiskResult;

/**
 * Service: Core financial risk computation engine.
 *
 * Formula:
 *   riskScore = (loanAmount / income) * 30
 *             + (100 - normalizedCredit) * 0.4
 *             + (marketVolatility * 20)
 *
 * creditScore (300–900) is normalized to 0–100 before use.
 * Final score is clamped to [0, 100].
 *
 * Risk Thresholds:
 *   0  – 30  → Low Risk
 *   31 – 70  → Medium Risk
 *   71 – 100 → High Risk
 */
public class RiskCalculator {

    // ── Risk threshold constants ───────────────────────────────────────────────
    private static final double LOW_MEDIUM_THRESHOLD    = 30.0;
    private static final double MEDIUM_HIGH_THRESHOLD   = 70.0;

    // Credit score range (CIBIL / standard)
    private static final double CREDIT_MIN = 300.0;
    private static final double CREDIT_MAX = 900.0;

    /**
     * Calculates a financial risk score based on the given parameters.
     *
     * @param income           Annual gross income (INR). Must be > 0.
     * @param loanAmount       Total outstanding loan amount (INR). >= 0.
     * @param creditScore      Credit score in range [300, 900].
     * @param marketVolatility Market volatility index in range [0.0, 1.0].
     * @return A {@link RiskResult} containing score, category, and advice.
     */
    public static RiskResult calculate(double income, double loanAmount,
                                       int creditScore, double marketVolatility) {

        // ── Guard: prevent division by zero ───────────────────────────────────
        if (income <= 0) income = 1.0;

        // ── Component 1: Debt-to-Income ratio ─────────────────────────────────
        // Higher loan-to-income → higher risk
        double debtRisk = (loanAmount / income) * 30.0;

        // ── Component 2: Credit score ─────────────────────────────────────────
        // Normalize credit (300–900) to 0–100 for the formula
        double normalizedCredit = Math.min(
            Math.max((creditScore - CREDIT_MIN) / (CREDIT_MAX - CREDIT_MIN) * 100.0, 0),
            100
        );
        double creditRisk = (100.0 - normalizedCredit) * 0.4;

        // ── Component 3: Market volatility ────────────────────────────────────
        double volatilityRisk = marketVolatility * 20.0;

        // ── Composite score (clamped to 0–100) ────────────────────────────────
        double raw = debtRisk + creditRisk + volatilityRisk;
        double riskScore = Math.min(100.0, Math.max(0.0, raw));

        // ── Classify and generate recommendation ──────────────────────────────
        String category;
        String recommendation;

        if (riskScore <= LOW_MEDIUM_THRESHOLD) {
            category = "Low Risk";
            recommendation =
                "✅  Your financial profile is healthy. Your debt obligations are well "
                + "within manageable limits and your credit history is strong. Consider "
                + "diversifying into moderate-risk growth assets such as index funds or "
                + "blue-chip equities to further maximize your wealth.";

        } else if (riskScore <= MEDIUM_HIGH_THRESHOLD) {
            category = "Medium Risk";
            recommendation =
                "⚠️  Your risk level is moderate. Focus on gradually reducing outstanding "
                + "loan balances to improve your debt-to-income ratio. Aim to improve "
                + "your credit score by keeping credit utilization below 30%. Maintain an "
                + "emergency fund covering at least 6 months of expenses and avoid "
                + "high-volatility investments for now.";

        } else {
            category = "High Risk";
            recommendation =
                "🚨  Your risk level is HIGH. Immediate corrective action is strongly "
                + "advised: prioritize debt repayment, avoid taking on new loans, and "
                + "consult a certified financial advisor. Consider liquidating volatile "
                + "assets (e.g. crypto) and redirecting funds toward building a stable "
                + "income base. Reducing market exposure will help safeguard your "
                + "financial stability.";
        }

        return new RiskResult(riskScore, category, recommendation);
    }
}
