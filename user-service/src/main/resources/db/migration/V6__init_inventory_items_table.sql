CREATE TABLE IF NOT EXISTS inventory_items (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    item_id BIGINT NOT NULL REFERENCES items(id) ON DELETE CASCADE,
    item_count INTEGER NOT NULL CHECK (item_count > 0),
    PRIMARY KEY (user_id, item_id)
);