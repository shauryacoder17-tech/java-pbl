package com.javapbl.model;

/**
 * Model: Holds the output of a risk calculation.
 * Encapsulates score, category label, and a recommendation message.
 */
public class RiskResult {

    private double riskScore;          // Computed score (0 – 100)
    private String category;           // "Low Risk" / "Medium Risk" / "High Risk"
    private String recommendation;     // Actionable advice based on score

    public RiskResult(double riskScore, String category, String recommendation) {
        this.riskScore      = riskScore;
        this.category       = category;
        this.recommendation = recommendation;
    }

    // ── Getters ────────────────────────────────────────────────────────────────
    public double getRiskScore()      { return riskScore; }
    public String getCategory()       { return category; }
    public String getRecommendation() { return recommendation; }

    @Override
    public String toString() {
        return String.format("RiskResult{score=%.1f, category='%s'}", riskScore, category);
    }
}
