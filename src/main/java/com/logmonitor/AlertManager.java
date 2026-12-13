package com.logmonitor;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class AlertManager {

    private static final long COOLDOWN_MS = 60_000;
    private static final Map<String, Long> lastRaised = new HashMap<>();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static synchronized void raise(String rule, String message) {
        long now = System.currentTimeMillis();
        Long previous = lastRaised.get(rule);
        if (previous != null && now - previous < COOLDOWN_MS) {
            return;
        }
        lastRaised.put(rule, now);

        String line = LocalDateTime.now().format(FMT) + " ALERT [" + rule + "] " + message;
        System.out.println(line);

        try (FileWriter writer = new FileWriter("logs/alerts.log", true)) {
            writer.write(line + System.lineSeparator());
        } catch (IOException e) {
            System.err.println("Could not write alert file: " + e.getMessage());
        }
    }
}