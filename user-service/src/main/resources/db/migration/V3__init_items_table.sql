CREATE TABLE IF NOT EXISTS items (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL CHECK (length(trim(title)) >= 1),
    price INTEGER NOT NULL CHECK (price > 0)
);