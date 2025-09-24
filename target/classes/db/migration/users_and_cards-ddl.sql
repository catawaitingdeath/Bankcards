CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       username VARCHAR(64) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       full_name VARCHAR(128),
                       enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE cards (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       card_number_encrypted VARCHAR(512) NOT NULL UNIQUE,
                       card_number_suffix VARCHAR(4) NOT NULL,
                       owner_id UUID NOT NULL,
                       expiry_date DATE NOT NULL,
                       card_status VARCHAR(32) NOT NULL,
                       balance NUMERIC(19, 2) NOT NULL,
                       CONSTRAINT fk_cards_owner FOREIGN KEY (owner_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_cards_owner ON cards (owner_id);
CREATE INDEX idx_cards_suffix ON cards (card_number_suffix);
CREATE INDEX idx_cards_status ON cards (card_status);