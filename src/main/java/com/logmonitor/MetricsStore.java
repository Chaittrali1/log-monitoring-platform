package com.logmonitor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MetricsStore {

    public static void save(MetricsCollector.Metrics m) {
        String sql = "INSERT INTO metrics (cpu, memory, disk) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, m.cpu());
            stmt.setDouble(2, m.memory());
            stmt.setDouble(3, m.disk());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Metrics save failed: " + e.getMessage());
        }
    }
}