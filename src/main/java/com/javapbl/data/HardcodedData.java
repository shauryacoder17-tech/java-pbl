package com.javapbl.data;

import com.javapbl.model.Investment;
import com.javapbl.model.User;

import java.util.Arrays;
import java.util.List;

/**
 * Data: Legacy reference class — kept for backward compatibility only.
 *
 * All live data is now served from SQLite (via the `db` package)
 * and enriched with live prices from the `api` package.
 * This class is no longer used by any controller or UI component.
 *
 * @deprecated Use {@link com.javapbl.db.UserRepository} and
 *             {@link com.javapbl.db.InvestmentRepository} instead.
 */
@Deprecated
public class HardcodedData {

    public static final List<User> SAMPLE_USERS = Arrays.asList(
        new User("Arjun Sharma",   850_000,  780, 200_000),
        new User("Priya Mehta",  1_200_000,  650, 800_000),
        new User("Rahul Gupta",    600_000,  720, 150_000),
        new User("Sneha Patel",  2_000_000,  820, 500_000)
    );

    public static final User DEFAULT_USER = SAMPLE_USERS.get(0);

    /** Returns the sum of all hardcoded investment amounts. */
    public static double getTotalInvestment() {
        return 1_000_000.0;  // 250k + 150k + 300k + 200k + 100k
    }
}
