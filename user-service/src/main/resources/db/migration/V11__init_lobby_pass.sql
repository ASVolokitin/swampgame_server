CREATE TABLE IF NOT EXISTS lobby_pass (
    lobby_id BIGINT NOT NULL REFERENCES lobbies(id) ON DELETE CASCADE,
    lobby_hash VARCHAR(255) NOT NULL,
    PRIMARY KEY (lobby_id, lobby_hash)
)