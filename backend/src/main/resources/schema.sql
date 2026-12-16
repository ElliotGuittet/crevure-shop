-- Provisoire : sera remplacé par le schéma de GUITTET.
CREATE TABLE IF NOT EXISTS composant (
    id     BIGINT PRIMARY KEY,
    type   VARCHAR(50)  NOT NULL,
    marque VARCHAR(100),
    nom    VARCHAR(255) NOT NULL,
    prix   NUMERIC(10, 2)
);
