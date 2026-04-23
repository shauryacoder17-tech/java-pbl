package com.javapbl.controller;

import com.javapbl.model.RiskResult;
import com.javapbl.service.RiskCalculator;

/**
 * Controller: Handles validation and risk calculation for the Risk Analyzer screen.
 * Decouples business logic from UI event handling.
 */
public class RiskAnalyzerController {

    // ── Validation ─────────────────────────────────────────────────────────────

    /**
     * Validates all raw string inputs from the UI form.
     *
     * @return null if all inputs are valid, or an error message string.
     */
    public String validate(String incomeStr, String loanStr, String creditStr) {

        // Validate income
        try {
            double income = Double.parseDouble(incomeStr.trim());
            if (income <= 0) return "Income must be greater than zero.";
        } catch (NumberFormatException e) {
            return "Please enter a valid numeric value for Income.";
        }

        // Validate loan amount
        try {
            double loan = Double.parseDouble(loanStr.trim());
            if (loan < 0) return "Loan amount cannot be negative.";
        } catch (NumberFormatException e) {
            return "Please enter a valid numeric value for Loan Amount.";
        }

        // Validate credit score
        try {
            int credit = Integer.parseInt(creditStr.trim());
            if (credit < 300 || credit > 900)
                return "Credit score must be between 300 and 900.";
        } catch (NumberFormatException e) {
            return "Please enter a valid integer for Credit Score (300–900).";
        }

        return null; // All valid
    }

    /**
     * Performs the actual risk calculation.
     * Assumes inputs have already been validated.
     *
     * @param income           Annual income (INR)
     * @param loanAmount       Outstanding loan (INR)
     * @param creditScore      Credit score [300–900]
     * @param marketVolatility Volatility index [0.0–1.0]
     * @return Computed {@link RiskResult}
     */
    public RiskResult calculate(double income, double loanAmount,
                                int creditScore, double marketVolatility) {
        return RiskCalculator.calculate(income, loanAmount, creditScore, marketVolatility);
    }
}
