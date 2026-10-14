package com.logmonitor;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LogReader {

    public static void main(String[] args) {
        DbConfig.validate();
        String filePath = "logs/sample.log";
        List<LogEntry> entries = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                LogEntry entry = LogParser.parse(line);
                entries.add(entry);
                System.out.println(entry);
            }
        } catch (IOException e) {
            System.out.println("Error reading log file: " + e.getMessage());
            return;
        }

        IncidentDetector.detect(entries);
        DatabaseManager.saveEntries(entries);
    }
}