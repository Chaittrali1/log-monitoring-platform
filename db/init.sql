USE log_monitor_db;

CREATE TABLE IF NOT EXISTS log_entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    log_date VARCHAR(20),
    log_time VARCHAR(20),
    severity VARCHAR(20),
    message TEXT
);