package com.logmonitor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportGenerator {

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
    }    public static void printSloReport() {
        String sql = "SELECT COUNT(*) AS total, "
                + "SUM(CASE WHEN severity = 'ERROR' THEN 1 ELSE 0 END) AS errors FROM log_entries";

        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                int total = rs.getInt("total");
                int errors = rs.getInt("errors");
                double sli = total == 0 ? 100.0 : 100.0 * (total - errors) / total;
                double target = 95.0;
                System.out.printf("%n--- SLI / SLO ---%n");
                System.out.printf("SLI (share of non-ERROR log lines): %.2f%%  |  SLO target: %.0f%%  ->  %s%n",
                        sli, target, sli >= target ? "MET" : "BREACHED");
            }
        } catch (SQLException e) {
            System.out.println("Database error while generating SLO report: " + e.getMessage());
        }
    }
       
        }
    