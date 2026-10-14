package com.logmonitor;

public class DbConfig {

    public static final String URL =
            getEnv("DB_URL", "jdbc:mysql://localhost:3306/log_monitor_db");
    public static final String USER = getEnv("DB_USER", "root");
    public static final String PASSWORD = getEnv("DB_PASSWORD", null);

    public static void validate() {
        if (PASSWORD == null) {
            System.err.println("ERROR: environment variable DB_PASSWORD is not set.");
            System.err.println("Set it before running, e.g. in CMD:  set DB_PASSWORD=yourpassword");
            System.exit(1);
        }
    }

    private static String getEnv(String name, String fallback) {
        String value = System.getenv(name);
        if (value == null || value.isEmpty()) {
            return fallback;
        }
        return value;
    }
}