CREATE TABLE IF NOT EXISTS shop_items (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL CHECK (length(trim(title)) >= 1),
    description TEXT CHECK (description IS NULL OR length(trim(description)) >= 1),
    item_id BIGINT NOT NULL REFERENCES items(id) ON DELETE CASCADE,
    item_count INTEGER NOT NULL CHECK (item_count > 0),
    total_price INTEGER NOT NULL CHECK (total_price > 0)
);