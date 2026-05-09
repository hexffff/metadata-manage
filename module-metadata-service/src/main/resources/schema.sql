CREATE TABLE IF NOT EXISTS mm_datasource (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    db_type VARCHAR(64),
    jdbc_url VARCHAR(512) NOT NULL,
    username VARCHAR(128),
    password VARCHAR(255),
    driver_class_name VARCHAR(255),
    default_flag TINYINT(1) NOT NULL DEFAULT 0,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    system_preset TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mm_metadata_collection (
    id VARCHAR(64) PRIMARY KEY,
    datasource_id VARCHAR(64) NOT NULL,
    datasource_name VARCHAR(128) NOT NULL,
    db_type VARCHAR(64),
    schema_name VARCHAR(255) NOT NULL DEFAULT '',
    status VARCHAR(32) NOT NULL,
    table_count INT NOT NULL DEFAULT 0,
    message VARCHAR(500),
    collected_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_mm_metadata_collection_ds_time (datasource_id, collected_at)
);

CREATE TABLE IF NOT EXISTS mm_metadata_snapshot (
    id VARCHAR(64) PRIMARY KEY,
    datasource_id VARCHAR(64) NOT NULL,
    datasource_name VARCHAR(128) NOT NULL,
    db_type VARCHAR(64),
    schema_name VARCHAR(255) NOT NULL DEFAULT '',
    table_name VARCHAR(255) NOT NULL,
    table_remark VARCHAR(500),
    column_count INT NOT NULL DEFAULT 0,
    primary_key_count INT NOT NULL DEFAULT 0,
    foreign_key_count INT NOT NULL DEFAULT 0,
    table_json LONGTEXT NOT NULL,
    collected_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_mm_metadata_snapshot_table (datasource_id, schema_name, table_name),
    INDEX idx_mm_metadata_snapshot_query (datasource_id, schema_name, table_name)
);

CREATE TABLE IF NOT EXISTS mm_chat_session (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255),
    summary TEXT NULL,
    last_message_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_mm_chat_session_last_message (last_message_at)
);

CREATE TABLE IF NOT EXISTS mm_chat_message (
    id VARCHAR(64) PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    role VARCHAR(32) NOT NULL,
    content LONGTEXT NOT NULL,
    references_text TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_mm_chat_message_session_time (session_id, created_at)
);

