-- ===== Etablissements (lieux de consultation) =====
CREATE TABLE etablissement (
    id   SERIAL PRIMARY KEY,
    nom  VARCHAR(150) NOT NULL UNIQUE
);

-- ===== Medicaments (on ne garde que le nom) =====
CREATE TABLE medicament (
    id   SERIAL PRIMARY KEY,
    nom  VARCHAR(150) NOT NULL UNIQUE
);

-- ===== Consultation : relie patient, medecin, etablissement et date_heure =====
CREATE TABLE consultation (
    id                SERIAL PRIMARY KEY,
    id_patient        INTEGER   NOT NULL REFERENCES patient(id) ON DELETE CASCADE,
    id_medecin        INTEGER   NOT NULL REFERENCES utilisateur(id),
    id_etablissement  INTEGER   NOT NULL REFERENCES etablissement(id),
    date_heure        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    temperature       NUMERIC(4,1),
    pouls             INTEGER,
    poids             NUMERIC(5,2),
    tension           VARCHAR(10)
);

-- ===== Ordonnance : les medicaments prescrits lors d'une consultation =====
CREATE TABLE prescription (
    id_consultation  INTEGER      NOT NULL REFERENCES consultation(id) ON DELETE CASCADE,
    id_medicament    INTEGER      NOT NULL REFERENCES medicament(id),
    posologie        VARCHAR(255) NOT NULL,
    PRIMARY KEY (id_consultation, id_medicament)
);

-- ===== Droits pour l'application =====
GRANT SELECT, INSERT, UPDATE, DELETE ON etablissement, medicament, consultation, prescription TO centre_app;
GRANT USAGE, SELECT ON SEQUENCE etablissement_id_seq, medicament_id_seq, consultation_id_seq TO centre_app;

-- ===== Donnees de depart =====
INSERT INTO etablissement (nom) VALUES
    ('Centre medical - Site principal'),
    ('Centre medical - Annexe Nord'),
    ('Centre medical - Annexe Sud');

INSERT INTO medicament (nom) VALUES
    ('Paracetamol 500 mg'),
    ('Amoxicilline 500 mg'),
    ('Ibuprofene 400 mg');