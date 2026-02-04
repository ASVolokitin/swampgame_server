CREATE TABLE IF NOT EXISTS lobbies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(64) NOT NULL DEFAULT 'Undefined dimension',
    host_user_id BIGINT NOT NULL,
    move_timeout INTEGER NOT NULL CHECK (move_timeout > 4 AND move_timeout < 31),
    capacity INTEGER NOT NULL CHECK (capacity > 2 AND capacity < 14),
    is_private BOOLEAN NOT NULL DEFAULT FALSE
);