package com.javapbl.db;

import com.javapbl.model.Investment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DB: Repository for Investment CRUD operations.
 * All queries run against the `investments` table in SQLite.
 */
public class InvestmentRepository {

    // ── Read ──────────────────────────────────────────────────────────────────

    /** Returns all investments belonging to a specific user. */
    public List<Investment> findByUserId(int userId) throws SQLException {
        List<Investment> list = new ArrayList<>();
        String sql = "SELECT * FROM investments WHERE user_id = ? ORDER BY id";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Returns total count of investment records across all users. */
    public int count() throws SQLException {
        try (Statement s = DatabaseManager.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM investments")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /** Inserts an investment record. Returns the generated primary key. */
    public int insert(Investment inv) throws SQLException {
        String sql = """
            INSERT INTO investments
              (user_id, name, type, symbol, api_type, amount, purchase_price, quantity, risk_level)
            VALUES (?,?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, inv.getUserId());
            ps.setString(2, inv.getName());
            ps.setString(3, inv.getType());
            ps.setString(4, inv.getSymbol());    // may be null for bonds
            ps.setString(5, inv.getApiType());
            ps.setDouble(6, inv.getAmount());
            ps.setDouble(7, inv.getPurchasePrice());
            ps.setDouble(8, inv.getQuantity());
            ps.setString(9, inv.getRiskLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private Investment mapRow(ResultSet rs) throws SQLException {
        return new Investment(
            rs.getInt   ("id"),
            rs.getInt   ("user_id"),
            rs.getString("name"),
            rs.getString("type"),
            rs.getString("symbol"),
            rs.getString("api_type"),
            rs.getDouble("amount"),
            rs.getDouble("purchase_price"),
            rs.getDouble("quantity"),
            rs.getString("risk_level")
        );
    }
}
