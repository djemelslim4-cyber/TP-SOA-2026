-- =====================================================================
-- SangLink : script de création de la base MySQL + jeu de données de test
-- Exécution : mysql -u root -p < banque_sang.sql   (ou onglet SQL de phpMyAdmin / XAMPP)
-- =====================================================================

DROP DATABASE IF EXISTS banque_sang;
CREATE DATABASE banque_sang CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE banque_sang;

-- ---------------------------------------------------------------------
-- Table donneur
-- ---------------------------------------------------------------------
CREATE TABLE donneur (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    cin             CHAR(8)      NOT NULL,
    nom             VARCHAR(60)  NOT NULL,
    prenom          VARCHAR(60)  NOT NULL,
    sexe            CHAR(1)      NOT NULL,
    date_naissance  DATE         NOT NULL,
    poids           DOUBLE       NOT NULL,
    groupe_sanguin  VARCHAR(3)   NOT NULL,
    telephone       VARCHAR(8)   NULL,
    email           VARCHAR(100) NULL,
    dernier_don     DATE         NULL,
    actif           BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uk_donneur_cin UNIQUE (cin),
    CONSTRAINT ck_donneur_sexe   CHECK (sexe IN ('H', 'F')),
    CONSTRAINT ck_donneur_poids  CHECK (poids >= 50),
    CONSTRAINT ck_donneur_groupe CHECK (groupe_sanguin IN ('O-','O+','A-','A+','B-','B+','AB-','AB+'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Table poche (poche de sang collectée auprès d'un donneur)
-- ---------------------------------------------------------------------
CREATE TABLE poche (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    donneur_id       BIGINT      NOT NULL,
    groupe_sanguin   VARCHAR(3)  NOT NULL,
    type_produit     VARCHAR(20) NOT NULL,
    volume           INT         NOT NULL,
    date_collecte    DATE        NOT NULL,
    date_peremption  DATE        NOT NULL,
    statut           VARCHAR(12) NOT NULL DEFAULT 'disponible',
    PRIMARY KEY (id),
    -- ON DELETE RESTRICT : impossible de supprimer un donneur qui a des poches (traçabilité)
    CONSTRAINT fk_poche_donneur FOREIGN KEY (donneur_id) REFERENCES donneur (id) ON DELETE RESTRICT,
    CONSTRAINT ck_poche_volume  CHECK (volume BETWEEN 200 AND 500),
    CONSTRAINT ck_poche_produit CHECK (type_produit IN ('sang_total','globules_rouges','plasma','plaquettes')),
    CONSTRAINT ck_poche_statut  CHECK (statut IN ('disponible','reservee','utilisee','perimee')),
    CONSTRAINT ck_poche_dates   CHECK (date_peremption > date_collecte)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Jeu de données de test (identique au fichier banque-sang.xml)
-- ---------------------------------------------------------------------
INSERT INTO donneur (cin, nom, prenom, sexe, date_naissance, poids, groupe_sanguin, telephone, email, dernier_don, actif) VALUES
('09876543', 'Ben Salah', 'Amine',   'H', '1995-03-12', 78.5, 'O-',  '98123456', NULL,                     '2026-11-20', TRUE),
('12345678', 'Trabelsi',  'Sarra',   'F', '1999-07-25', 58,   'A+',  NULL,       'sarra.trabelsi@mail.tn', '2026-06-15', TRUE),
('11223344', 'Kammoun',   'Youssef', 'H', '1988-11-03', 85,   'B+',  '22456789', NULL,                     '2026-10-20', TRUE),
('55667788', 'Jmal',      'Rim',     'F', '2001-01-30', 52,   'AB-', '50111222', NULL,                     NULL,         FALSE),
('99887766', 'Ellouze',   'Mehdi',   'H', '1979-05-18', 92,   'O+',  NULL,       'mehdi.ellouze@mail.tn',  '2026-11-28', TRUE),
('44556677', 'Chaabane',  'Nour',    'F', '1993-09-09', 61,   'A-',  '27333444', NULL,                     NULL,         TRUE);

INSERT INTO poche (donneur_id, groupe_sanguin, type_produit, volume, date_collecte, date_peremption, statut) VALUES
(1, 'O-', 'globules_rouges', 450, '2026-11-20', '2027-01-01', 'disponible'),
(2, 'A+', 'plasma',          250, '2026-06-15', '2027-06-15', 'disponible'),
(3, 'B+', 'sang_total',      450, '2026-10-20', '2026-11-24', 'reservee'),
(5, 'O+', 'plaquettes',      300, '2026-08-11', '2026-08-16', 'perimee'),
(1, 'O-', 'plasma',          250, '2026-05-01', '2027-05-01', 'utilisee'),
(5, 'O+', 'globules_rouges', 450, '2026-11-28', '2027-01-09', 'disponible');

-- Vérification rapide
SELECT groupe_sanguin, COUNT(*) AS poches_disponibles, SUM(volume) AS volume_ml
FROM poche WHERE statut = 'disponible' GROUP BY groupe_sanguin;
