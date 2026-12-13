USE log_monitor_db;

CREATE TABLE IF NOT EXISTS log_entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    log_date VARCHAR(20),
    log_time VARCHAR(20),
    severity VARCHAR(20),
    message TEXT,
    entry_hash CHAR(64) NOT NULL,
    UNIQUE KEY uq_entry_hash (entry_hash)
);

CREATE TABLE IF NOT EXISTS metrics (
    id INT AUTO_INCREMENT PRIMARY KEY,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    cpu DOUBLE,
    memory DOUBLE,
    disk DOUBLE
);