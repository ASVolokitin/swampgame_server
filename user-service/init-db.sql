CREATE DATABASE IF NOT EXISTS users_db;

\c users_db;

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    telegram_id BIGINT UNIQUE NOT NULL,
    username VARCHAR(100),
    level INTEGER,
    xp INTEGER
);