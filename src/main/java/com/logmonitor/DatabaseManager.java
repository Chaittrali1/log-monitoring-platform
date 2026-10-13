package com.logmonitor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class DatabaseManager {

    public static void saveEntries(List<LogEntry> entries) {
        String sql = "INSERT INTO log_entries (log_date, log_time, severity, message) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (LogEntry entry : entries) {
                stmt.setString(1, entry.getDate());
                stmt.setString(2, entry.getTime());
                stmt.setString(3, entry.getSeverity().toString());
                stmt.setString(4, entry.getMessage());
                stmt.executeUpdate();
            }

            System.out.println("Saved " + entries.size() + " entries to database.");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}