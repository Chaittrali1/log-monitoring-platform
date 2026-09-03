package com.logmonitor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://localhost:3306/log_monitor_db";
    private static final String USER = "root";
    private static final String PASSWORD = "my.SQL@455";

    public static void saveEntries(List<LogEntry> entries) {
        String sql = "INSERT INTO log_entries (log_date, log_time, severity, message) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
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