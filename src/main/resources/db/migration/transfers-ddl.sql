CREATE TABLE transfers (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           from_card_id UUID NOT NULL,
                           to_card_id UUID NOT NULL,
                           amount NUMERIC(19, 2) NOT NULL,
                           created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                           CONSTRAINT fk_transfers_from FOREIGN KEY (from_card_id) REFERENCES cards (id),
                           CONSTRAINT fk_transfers_to FOREIGN KEY (to_card_id) REFERENCES cards (id)
);