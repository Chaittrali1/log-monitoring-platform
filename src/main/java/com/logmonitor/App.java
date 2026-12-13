package com.logmonitor;

public class App {
    public static void main(String[] args) {
        DbConfig.validate();
        ReportGenerator.printSeverityReport();
        ReportGenerator.printSloReport();
    }
}