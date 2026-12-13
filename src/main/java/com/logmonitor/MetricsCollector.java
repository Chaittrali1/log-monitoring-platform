package com.logmonitor;

import java.io.File;
import java.lang.management.ManagementFactory;

public class MetricsCollector {

    public record Metrics(double cpu, double memory, double disk) {}

    public static Metrics collect() {
        com.sun.management.OperatingSystemMXBean os =
                (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        double cpu = os.getCpuLoad() * 100;
        if (Double.isNaN(cpu) || cpu < 0) {
            cpu = 0;
        }

        double total = os.getTotalMemorySize();
        double memory = 100.0 * (total - os.getFreeMemorySize()) / total;

        File root = new File(".").getAbsoluteFile();
        double disk = 100.0 * (root.getTotalSpace() - root.getUsableSpace()) / root.getTotalSpace();

        return new Metrics(cpu, memory, disk);
    }
}