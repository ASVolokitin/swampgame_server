CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    telegram_id BIGINT UNIQUE NOT NULL,
    username VARCHAR(100),
    level INTEGER CHECK (level > 0),
    xp INTEGER CHECK (xp >= 0),
    balance BIGINT CHECK (balance >= 0),
    photo_url VARCHAR (256)
);