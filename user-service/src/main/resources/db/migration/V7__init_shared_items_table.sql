CREATE TABLE IF NOT EXISTS shared_items (
    owner_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    friend_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    item_id BIGINT NOT NULL REFERENCES items(id) ON DELETE CASCADE,
    item_count INTEGER NOT NULL CHECK (item_count >= 0),
    PRIMARY KEY (owner_id, friend_id, item_id),
    CHECK (owner_id <> friend_id)
);

