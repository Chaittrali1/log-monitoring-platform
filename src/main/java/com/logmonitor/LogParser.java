package com.logmonitor;

public class LogParser {

    public static LogEntry parse(String rawLine) {
        String[] parts = rawLine.split(" ", 4);

        if (parts.length < 4) {
            return new LogEntry("UNKNOWN", "UNKNOWN", Severity.UNKNOWN, rawLine);
        }

        String date = parts[0];
        String time = parts[1];
        String severityText = parts[2];
        String message = parts[3];

        Severity severity;
        try {
            severity = Severity.valueOf(severityText);
        } catch (IllegalArgumentException e) {
            severity = Severity.UNKNOWN;
        }

        return new LogEntry(date, time, severity, message);
    }
}