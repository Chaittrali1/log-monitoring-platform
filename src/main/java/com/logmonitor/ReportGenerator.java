package com.logmonitor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportGenerator {

    private static final String URL = "jdbc:mysql://localhost:3306/log_monitor_db";
    private static final String USER = "root";
    private static final String PASSWORD = "my.SQL@455";

    public static void printSeverityReport() {
        String sql = "SELECT severity, COUNT(*) AS total FROM log_entries GROUP BY severity";

        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n--- Severity Report (all-time, from database) ---");

            while (rs.next()) {
                String severity = rs.getString("severity");
                int total = rs.getInt("total");
                System.out.println(severity + ": " + total);
            }

        } catch (SQLException e) {
            System.out.println("Database error while generating report: " + e.getMessage());
        }
    }
}