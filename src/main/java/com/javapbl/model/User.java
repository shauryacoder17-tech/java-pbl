package com.javapbl.model;

/**
 * Model: User financial profile.
 * Now includes an `id` field populated from the SQLite database.
 */
public class User {

    private int id;              // Primary key from DB (-1 for unsaved)
    private String name;
    private double income;       // Annual gross income (INR)
    private int creditScore;     // Credit score (300 – 900, CIBIL standard)
    private double loanAmount;   // Total outstanding loan (INR)

    /** Constructor for creating a new user (before DB insert). */
    public User(String name, double income, int creditScore, double loanAmount) {
        this(-1, name, income, creditScore, loanAmount);
    }

    /** Constructor when loading a user from the database. */
    public User(int id, String name, double income, int creditScore, double loanAmount) {
        this.id          = id;
        this.name        = name;
        this.income      = income;
        this.creditScore = creditScore;
        this.loanAmount  = loanAmount;
    }

    // ── Getters ────────────────────────────────────────────────────────────────
    public int    getId()           { return id; }
    public String getName()         { return name; }
    public double getIncome()       { return income; }
    public int    getCreditScore()  { return creditScore; }
    public double getLoanAmount()   { return loanAmount; }

    @Override
    public String toString() {
        return String.format("User{id=%d, name='%s', income=%.0f, credit=%d, loan=%.0f}",
                id, name, income, creditScore, loanAmount);
    }
}
