package com.javapbl.db;

import com.javapbl.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DB: Repository for User CRUD operations.
 * All queries run against the `users` table in SQLite.
 */
public class UserRepository {

    // ── Read ──────────────────────────────────────────────────────────────────

    /** Returns all users in the database. */
    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Returns a specific user by primary key. Returns null if not found. */
    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    /** Returns the first user (default dashboard profile). */
    public User findFirst() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY id LIMIT 1";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    /** Returns the total count of user records. */
    public int count() throws SQLException {
        try (Statement s = DatabaseManager.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM users")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /**
     * Inserts a user and returns the generated primary key.
     * @return new user ID, or -1 on failure.
     */
    public int insert(User user) throws SQLException {
        String sql = "INSERT INTO users (name, income, credit_score, loan_amount) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName());
            ps.setDouble(2, user.getIncome());
            ps.setInt   (3, user.getCreditScore());
            ps.setDouble(4, user.getLoanAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt   ("id"),
            rs.getString("name"),
            rs.getDouble("income"),
            rs.getInt   ("credit_score"),
            rs.getDouble("loan_amount")
        );
    }
}
