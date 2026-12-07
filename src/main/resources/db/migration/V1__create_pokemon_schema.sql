CREATE TABLE pokemon (
    id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    generation INTEGER NOT NULL,
    description VARCHAR(2000),
    evolution VARCHAR(1000),
    image_path VARCHAR(512),
    hp INTEGER NOT NULL,
    attack INTEGER NOT NULL,
    defense INTEGER NOT NULL,
    sp_attack INTEGER NOT NULL,
    sp_defense INTEGER NOT NULL,
    speed INTEGER NOT NULL
);

CREATE TABLE pokemon_type (
    pokemon_id INTEGER NOT NULL,
    type_order INTEGER NOT NULL,
    type VARCHAR(30) NOT NULL,
    PRIMARY KEY (pokemon_id, type_order),
    CONSTRAINT fk_pokemon_type_pokemon FOREIGN KEY (pokemon_id)
        REFERENCES pokemon (id) ON DELETE CASCADE
);

CREATE TABLE pokemon_ability (
    pokemon_id INTEGER NOT NULL,
    ability_order INTEGER NOT NULL,
    ability VARCHAR(100) NOT NULL,
    PRIMARY KEY (pokemon_id, ability_order),
    CONSTRAINT fk_pokemon_ability_pokemon FOREIGN KEY (pokemon_id)
        REFERENCES pokemon (id) ON DELETE CASCADE
);

CREATE INDEX idx_pokemon_generation ON pokemon (generation);
CREATE INDEX idx_pokemon_name ON pokemon (name);
