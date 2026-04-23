package com.javapbl.db;

import com.javapbl.model.Investment;
import com.javapbl.model.User;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * DB: Seeds the database with initial sample data on first launch.
 *
 * Checks whether data already exists before inserting — idempotent and
 * safe to call every time the application starts.
 *
 * Data mirrors real Indian financial assets with live-API-compatible symbols:
 *   Stocks / Index → Yahoo Finance (e.g. "RELIANCE.NS", "^NSEI")
 *   Crypto         → CoinGecko    (e.g. "bitcoin", "ethereum")
 *   Bonds          → No live API, shown at purchase value
 */
public class DatabaseSeeder {

    private final UserRepository       userRepo   = new UserRepository();
    private final InvestmentRepository investRepo = new InvestmentRepository();

    /**
     * Seeds the database if it is empty. Does nothing if data exists.
     * @throws SQLException on any DB error.
     */
    public void seedIfEmpty() throws SQLException {
        if (userRepo.count() > 0) {
            System.out.println("[DB] Already seeded — skipping.");
            return;
        }

        System.out.println("[DB] Seeding database...");

        // ── Users ─────────────────────────────────────────────────────────────
        int uid1 = userRepo.insert(new User("Arjun Sharma",   850_000,  780, 200_000));
        int uid2 = userRepo.insert(new User("Priya Mehta",  1_200_000,  650, 800_000));
        int uid3 = userRepo.insert(new User("Rahul Gupta",    600_000,  720, 150_000));
        int uid4 = userRepo.insert(new User("Sneha Patel",  2_000_000,  820, 500_000));

        // ── Investments for Arjun (default dashboard user) ────────────────────
        // Quantities are approximate:  quantity = amount / purchasePrice
        List<Investment> investments = Arrays.asList(
            // Stocks (Yahoo Finance symbol: RELIANCE.NS)
            new Investment(uid1, "Reliance Industries", "Stocks",
                           "RELIANCE.NS", "stock",
                           250_000, 2_456.50, 101.8, "Medium"),

            // Crypto — Bitcoin (CoinGecko id: bitcoin)
            new Investment(uid1, "Bitcoin", "Crypto",
                           "bitcoin", "crypto",
                           150_000, 6_500_000.0, 0.0231, "High"),

            // Bonds — no live API, stays at purchase value
            new Investment(uid1, "India 10Y Govt Bond", "Bonds",
                           null, "none",
                           300_000, 100.0, 3_000.0, "Low"),

            // Index Fund — Nifty 50 (Yahoo Finance: ^NSEI)
            new Investment(uid1, "Nifty 50 Index Fund", "Index Fund",
                           "^NSEI", "index",
                           200_000, 22_350.0, 8.95, "Low"),

            // Crypto — Ethereum (CoinGecko id: ethereum)
            new Investment(uid1, "Ethereum", "Crypto",
                           "ethereum", "crypto",
                           100_000, 180_000.0, 0.556, "High")
        );

        for (Investment inv : investments) investRepo.insert(inv);

        System.out.printf("[DB] Seeded %d users, %d investments.%n",
                          4, investments.size());
    }
}
