package com.logmonitor;

import java.util.List;

public class IncidentDetector {

    private static final int ERROR_THRESHOLD = 2;

    public static void detect(List<LogEntry> entries) {
        int errorCount = 0;

        for (LogEntry entry : entries) {
            if (entry.getSeverity() == Severity.ERROR) {
                errorCount++;
            }
        }

        System.out.println("\n--- Incident Analysis ---");
        System.out.println("Total ERROR entries found: " + errorCount);

        if (errorCount > ERROR_THRESHOLD) {
            System.out.println("INCIDENT DETECTED: Error count (" + errorCount +
                    ") exceeded threshold (" + ERROR_THRESHOLD + ")");
        } else {
            System.out.println("No incident detected. System within normal range.");
        }
    }
}