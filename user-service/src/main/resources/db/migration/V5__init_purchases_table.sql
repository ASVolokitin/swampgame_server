CREATE TABLE IF NOT EXISTS purchases (
    id BIGSERIAL PRIMARY KEY,
    shop_item_id BIGINT NOT NULL REFERENCES shop_items(id) ON DELETE SET NULL,
    count INTEGER NOT NULL CHECK (count > 0),
    total_price BIGINT NOT NULL CHECK (total_price >= 0),
    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);