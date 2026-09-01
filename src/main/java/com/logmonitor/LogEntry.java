package com.logmonitor;

public class LogEntry {
    private String date;
    private String time;
    private Severity severity;
    private String message;

    public LogEntry(String date, String time, Severity severity, String message) {
        this.date = date;
        this.time = time;
        this.severity = severity;
        this.message = message;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "[" + date + " " + time + "] " + severity + " - " + message;
    }
}