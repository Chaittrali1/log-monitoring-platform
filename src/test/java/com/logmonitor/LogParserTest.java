package com.logmonitor;

public class LogParserTest {

    public static void main(String[] args) {
        LogEntry e = LogParser.parse("2026-08-25 09:17:22 ERROR Database connection failed: timeout after 30s");
        check(e.getSeverity() == Severity.ERROR, "severity is ERROR");
        check(e.getDate().equals("2026-08-25"), "date parsed");
        check(e.getTime().equals("09:17:22"), "time parsed");
        check(e.getMessage().equals("Database connection failed: timeout after 30s"), "message parsed");
        check(LogParser.parse("garbage").getSeverity() == Severity.UNKNOWN, "malformed line is UNKNOWN");
        check(LogParser.parse("2026-08-25 09:00:00 BOGUS hi").getSeverity() == Severity.UNKNOWN, "bad level is UNKNOWN");
        System.out.println("All tests passed");
    }
    private static void check(boolean ok, String name) {
        if (!ok) {
            System.err.println("FAILED: " + name);
            System.exit(1);
        }
    }
}