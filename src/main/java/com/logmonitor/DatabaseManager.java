package com.logmonitor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.List;

public class DatabaseManager {

    public static void saveEntries(List<LogEntry> entries) {
        String sql = "INSERT IGNORE INTO log_entries "
                + "(log_date, log_time, severity, message, entry_hash) "
                + "VALUES (?, ?, ?, ?, ?)";

        int inserted = 0;
        int skipped = 0;

        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (LogEntry entry : entries) {
                stmt.setString(1, entry.getDate());
                stmt.setString(2, entry.getTime());
                stmt.setString(3, entry.getSeverity().toString());
                stmt.setString(4, entry.getMessage());
                stmt.setString(5, hash(entry));

                if (stmt.executeUpdate() == 1) {
                    inserted++;
                } else {
                    skipped++;
                }
            }

            System.out.println("Saved " + inserted + " new entries, skipped "
                    + skipped + " duplicates.");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static String hash(LogEntry entry) {
        String text = entry.getDate() + "|" + entry.getTime() + "|"
                + entry.getSeverity() + "|" + entry.getMessage();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}