CREATE TABLE IF NOT EXISTS regions (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS countries (
    name TEXT PRIMARY KEY NOT NULL,
    region_id INTEGER NOT NULL REFERENCES regions(id)
);

CREATE TABLE IF NOT EXISTS indicators (
    country TEXT PRIMARY KEY NOT NULL REFERENCES countries(name),
    happiness_rank INTEGER NOT NULL,
    happiness_score REAL NOT NULL,
    standard_error REAL NOT NULL,
    economy REAL NOT NULL,
    family REAL NOT NULL,
    health REAL NOT NULL,
    freedom REAL NOT NULL,
    trust REAL NOT NULL,
    generosity REAL NOT NULL,
    residual REAL NOT NULL
);
