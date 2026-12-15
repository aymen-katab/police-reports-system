-- Police Reports and Cases Management System - relational schema (SQLite)
-- The program creates these tables automatically on first run (DatabaseConnection.initialize()).
-- This file is provided for documentation and for the report/presentation.

CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT    NOT NULL UNIQUE,
    full_name     TEXT    NOT NULL,
    password_hash TEXT    NOT NULL,          -- SHA-256, never the plain password
    role          TEXT    NOT NULL,          -- POLICE_MEMBER | OFFICER | STATION_CHIEF
    active        INTEGER NOT NULL DEFAULT 1 -- 1 = active, 0 = suspended
);

CREATE TABLE IF NOT EXISTS reports (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    report_seq    INTEGER NOT NULL,          -- running number inside the year
    report_year   INTEGER NOT NULL,
    report_number TEXT    NOT NULL UNIQUE,   -- e.g. 125/2026
    reporter_name TEXT    NOT NULL,
    report_date   TEXT    NOT NULL,          -- yyyy-MM-dd
    subject       TEXT    NOT NULL,
    registered_by INTEGER NOT NULL REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS cases (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    case_number TEXT    NOT NULL UNIQUE,     -- e.g. C-125/2026
    report_id   INTEGER NOT NULL UNIQUE REFERENCES reports(id), -- one case per report
    status      TEXT    NOT NULL,            -- Open | Under Investigation | Closed
    opened_by   INTEGER NOT NULL REFERENCES users(id),
    opened_date TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS case_updates (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    case_id     INTEGER NOT NULL REFERENCES cases(id),
    note        TEXT    NOT NULL,
    status      TEXT    NOT NULL,
    update_date TEXT    NOT NULL,
    updated_by  INTEGER NOT NULL REFERENCES users(id)
);
