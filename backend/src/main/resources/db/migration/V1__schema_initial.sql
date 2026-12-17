-- =====================================================================
-- crevure-shop : schéma initial PostgreSQL
-- Nommé au format Flyway (V1__...) pour être appliqué au démarrage du back Java.
-- Périmètre V1 : catalogue de composants + configurations générées par l'IA.
-- Hors périmètre (plus tard) : clients, admin, commandes, stock.
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Catégories de composants
-- ---------------------------------------------------------------------
CREATE TABLE categorie (
    id            SMALLSERIAL PRIMARY KEY,
    code          VARCHAR(30)  NOT NULL UNIQUE,   -- 'cpu', 'motherboard'... (= nom du fichier du dataset)
    libelle       VARCHAR(60)  NOT NULL,          -- 'Processeur', 'Carte mère'...
    obligatoire   BOOLEAN      NOT NULL DEFAULT TRUE,  -- requis dans une config complète ?
    ordre         SMALLINT     NOT NULL DEFAULT 0      -- ordre d'affichage
);

INSERT INTO categorie (code, libelle, obligatoire, ordre) VALUES
    ('cpu',           'Processeur',       TRUE,  1),
    ('cpu-cooler',    'Refroidissement',  TRUE,  2),
    ('motherboard',   'Carte mère',       TRUE,  3),
    ('memory',        'Mémoire vive',     TRUE,  4),
    ('internal-hard-drive', 'Stockage',   TRUE,  5),
    ('video-card',    'Carte graphique',  FALSE, 6),   -- facultative si iGPU
    ('case',          'Boîtier',          TRUE,  7),
    ('power-supply',  'Alimentation',     TRUE,  8);

-- ---------------------------------------------------------------------
-- 2. Composants
--    - specs : toutes les caractéristiques brutes du dataset (JSONB),
--      utiles pour l'affichage et pour le prompt envoyé à Ollama.
--    - colonnes "compat_*" : uniquement ce qui sert à filtrer les
--      incompatibilités (fonctionnalité "config manuelle", plus tard).
--      NULL = non applicable à la catégorie ou inconnu.
-- ---------------------------------------------------------------------
CREATE TABLE composant (
    id                 BIGSERIAL     PRIMARY KEY,
    categorie_id       SMALLINT      NOT NULL REFERENCES categorie(id),
    nom                VARCHAR(255)  NOT NULL,
    marque             VARCHAR(100),
    prix               NUMERIC(10,2) CHECK (prix IS NULL OR prix >= 0),  -- NULL = pas de prix => non proposé
    image_url          TEXT,
    actif              BOOLEAN       NOT NULL DEFAULT TRUE,
    specs              JSONB         NOT NULL DEFAULT '{}'::jsonb,

    -- Compatibilité
    compat_socket            VARCHAR(20),    -- CPU, carte mère : 'AM5', 'LGA1700'...
    compat_sockets_supportes VARCHAR(20)[],  -- ventirad : liste de sockets
    compat_type_memoire      VARCHAR(10),    -- carte mère, RAM : 'DDR4', 'DDR5'
    compat_format            VARCHAR(20),    -- carte mère : 'ATX', 'Micro ATX', 'Mini ITX'
    compat_formats_supportes VARCHAR(20)[],  -- boîtier : formats de carte mère acceptés
    compat_longueur_gpu_mm   SMALLINT,       -- carte graphique : longueur
    compat_longueur_gpu_max_mm SMALLINT,     -- boîtier : longueur GPU max
    compat_consommation_w    SMALLINT,       -- CPU, GPU : TDP / conso estimée
    compat_puissance_w       SMALLINT,       -- alimentation : puissance fournie

    cree_le            TIMESTAMPTZ   NOT NULL DEFAULT now(),
    modifie_le         TIMESTAMPTZ   NOT NULL DEFAULT now(),

    UNIQUE (categorie_id, nom)   -- le dataset n'a pas de référence produit : le nom sert de clé d'import
);

CREATE INDEX idx_composant_categorie_prix ON composant (categorie_id, prix) WHERE actif;
CREATE INDEX idx_composant_socket         ON composant (compat_socket);
CREATE INDEX idx_composant_type_memoire   ON composant (compat_type_memoire);
CREATE INDEX idx_composant_specs          ON composant USING GIN (specs);

-- ---------------------------------------------------------------------
-- 3. Configurations
--    Une ligne par config générée (par l'IA) ou composée (plus tard, à la main).
--    Pas encore de client : on identifie une config par une référence UUID
--    partageable (ex. /config/3f2a...). Un client_id viendra plus tard.
-- ---------------------------------------------------------------------
CREATE TYPE mode_configuration AS ENUM (
    'BUDGET',       -- le client donne un budget, l'IA choisit tout
    'COMPOSANTS',   -- le client impose des composants, l'IA complète
    'MANUEL'        -- (plus tard) le client choisit tout avec filtres de compat
);

CREATE TYPE statut_configuration AS ENUM (
    'EN_COURS',     -- génération IA en cours
    'GENEREE',      -- config prête
    'ERREUR'        -- l'IA a échoué / réponse invalide
);

CREATE TABLE configuration (
    id                BIGSERIAL     PRIMARY KEY,
    reference         UUID          NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    mode              mode_configuration   NOT NULL,
    statut            statut_configuration NOT NULL DEFAULT 'EN_COURS',

    -- Entrée du client
    budget            NUMERIC(10,2) CHECK (budget IS NULL OR budget > 0),
    preferences       JSONB         NOT NULL DEFAULT '{}'::jsonb,  -- plus tard : {"cpu":"AMD","gpu":"NVIDIA",...}

    -- Trace de l'IA (debug + amélioration des prompts)
    modele_ia         VARCHAR(100),   -- ex. 'llama3.1:8b'
    prompt            TEXT,
    reponse_brute     TEXT,
    explication       TEXT,           -- texte présenté au client

    prix_total        NUMERIC(10,2),  -- calculé à la génération (somme des lignes)
    cree_le           TIMESTAMPTZ   NOT NULL DEFAULT now(),

    CONSTRAINT budget_requis_en_mode_budget
        CHECK (mode <> 'BUDGET' OR budget IS NOT NULL)
);

-- ---------------------------------------------------------------------
-- 4. Composants d'une configuration
--    impose = TRUE : composant choisi par le client (mode COMPOSANTS / MANUEL)
--    impose = FALSE : composant ajouté par l'IA
--    prix_unitaire : prix figé au moment de la génération
-- ---------------------------------------------------------------------
CREATE TABLE configuration_composant (
    configuration_id  BIGINT        NOT NULL REFERENCES configuration(id) ON DELETE CASCADE,
    composant_id      BIGINT        NOT NULL REFERENCES composant(id),
    quantite          SMALLINT      NOT NULL DEFAULT 1 CHECK (quantite > 0),
    impose            BOOLEAN       NOT NULL DEFAULT FALSE,
    prix_unitaire     NUMERIC(10,2) NOT NULL CHECK (prix_unitaire >= 0),
    PRIMARY KEY (configuration_id, composant_id)
);

CREATE INDEX idx_config_composant_composant ON configuration_composant (composant_id);
