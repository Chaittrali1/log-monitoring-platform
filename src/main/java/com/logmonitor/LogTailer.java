package com.logmonitor;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class LogTailer {

    private static final long POLL_INTERVAL_MS = 1000;
    private static final long METRICS_INTERVAL_S = 10;
    private static final long WINDOW_MS = 60_000;
    private static final int ERRORS_IN_WINDOW = 3;
    private static final int CPU_LIMIT = intEnv("ALERT_CPU", 85);
    private static final int MEM_LIMIT = intEnv("ALERT_MEM", 90);
    private static final int DISK_LIMIT = intEnv("ALERT_DISK", 90);
    private static final Path HEARTBEAT =
            Path.of(System.getProperty("java.io.tmpdir"), "monitor.heartbeat");

    private static volatile boolean running = true;
    private static final Deque<Long> errorTimes = new ArrayDeque<>();

    public static void main(String[] args) throws InterruptedException {
        DbConfig.validate();

        String filePath = args.length > 0 ? args[0] : "logs/app.log";
        File file = new File(filePath);

        try {
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            file.createNewFile();
        } catch (IOException e) {
            System.err.println("ERROR: cannot create log file " + filePath + ": " + e.getMessage());
            System.exit(1);
        }

        final Thread mainThread = Thread.currentThread();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running = false;
            try {
                mainThread.join();
            } catch (InterruptedException e) {
                // exiting anyway
            }
        }));

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(LogTailer::sampleMetrics, 0, METRICS_INTERVAL_S, TimeUnit.SECONDS);

        System.out.println("Watching " + filePath + " (Ctrl+C to stop)");

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long position = raf.length();

            while (running) {
                long length = file.length();

                if (length < position) {
                    System.out.println("File was truncated or rotated. Restarting from the beginning.");
                    position = 0;
                }

                if (length > position) {
                    raf.seek(position);
                    List<LogEntry> batch = new ArrayList<>();
                    String line;

                    while ((line = raf.readLine()) != null) {
                        if (line.isBlank()) {
                            continue;
                        }
                        LogEntry entry = LogParser.parse(line);
                        System.out.println(entry);
                        batch.add(entry);
                        checkErrorWindow(entry);
                    }

                    position = raf.getFilePointer();

                    if (!batch.isEmpty()) {
                        DatabaseManager.saveEntries(batch);
                    }
                }

                beat();
                Thread.sleep(POLL_INTERVAL_MS);
            }
        } catch (IOException e) {
            System.err.println("Error reading log file: " + e.getMessage());
        }

        System.out.println("Stopped.");
    }

    private static void checkErrorWindow(LogEntry entry) {
        if (entry.getSeverity() != Severity.ERROR) {
            return;
        }
        long now = System.currentTimeMillis();
        errorTimes.addLast(now);
        while (!errorTimes.isEmpty() && now - errorTimes.peekFirst() > WINDOW_MS) {
            errorTimes.removeFirst();
        }
        if (errorTimes.size() >= ERRORS_IN_WINDOW) {
            AlertManager.raise("error-burst",
                    errorTimes.size() + " ERROR lines in the last 60 seconds");
        }
    }

    private static void sampleMetrics() {
        try {
            MetricsCollector.Metrics m = MetricsCollector.collect();
            System.out.printf("[metrics] cpu=%.1f%% mem=%.1f%% disk=%.1f%%%n",
                    m.cpu(), m.memory(), m.disk());
            MetricsStore.save(m);

            if (m.cpu() >= CPU_LIMIT) {
                AlertManager.raise("cpu-high", String.format("CPU at %.1f%%", m.cpu()));
            }
            if (m.memory() >= MEM_LIMIT) {
                AlertManager.raise("memory-high", String.format("Memory at %.1f%%", m.memory()));
            }
            if (m.disk() >= DISK_LIMIT) {
                AlertManager.raise("disk-high", String.format("Disk at %.1f%%", m.disk()));
            }
        } catch (Exception e) {
            System.err.println("Metrics sampling failed: " + e.getMessage());
        }
    }

    private static void beat() {
        try {
            Files.writeString(HEARTBEAT, String.valueOf(System.currentTimeMillis()));
        } catch (IOException e) {
            // heartbeat is best effort
        }
    }

    private static int intEnv(String name, int fallback) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}