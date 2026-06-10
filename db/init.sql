-- =====================================================================
--  Schéma de la base "coffre" — v1 : mots de passe HASHÉS avec BCrypt.
--  Plus jamais de mot de passe en clair en base.
-- =====================================================================
CREATE TABLE IF NOT EXISTS mages (
    id          UUID         DEFAULT gen_random_uuid() PRIMARY KEY,
    username    VARCHAR(40)  NOT NULL UNIQUE,
    password    VARCHAR(80)  NOT NULL,     -- bcrypt $2b$10$... (60 caractères)
    role        VARCHAR(20)  NOT NULL DEFAULT 'MAGE',
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);
CREATE TABLE IF NOT EXISTS loots (
    id          UUID         DEFAULT gen_random_uuid() PRIMARY KEY,
    mage_id     UUID         NOT NULL REFERENCES mages(id) ON DELETE CASCADE,
    nom         VARCHAR(100) NOT NULL,
    valeur_or   INT          NOT NULL DEFAULT 0,
    description TEXT,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Comptes de démo (mots de passe ci-dessous, hashés en BCrypt rounds=10)
--   gandalf   / mithrandir
--   saroumane / palantir
--   archimage / admin42
INSERT INTO mages (username, password, role) VALUES
  ('gandalf',   '$2b$10$Pb8OgmApxwrC.nhlAAL35.NmEL/7VCc3GYehNp6Z4ehOlAHT8TsCW', 'MAGE'),
  ('saroumane', '$2b$10$0xJDLaBmRxQ1K6KX64S3vuCfVaKn/jm17lpXIgCN2ptBuLrQULDXW', 'MAGE'),
  ('archimage', '$2b$10$H1tEFgHAeDRgSXcoX/EpHOWS/51x1GBpGUcFVKrbSaQp0QSt1CeNm', 'ADMIN')
ON CONFLICT (username) DO NOTHING;

INSERT INTO loots (mage_id, nom, valeur_or, description)
SELECT m.id, 'Bâton de Maïar', 420, 'Bâton de combat de Mithrandir'
FROM mages m WHERE m.username='gandalf' ON CONFLICT DO NOTHING;
INSERT INTO loots (mage_id, nom, valeur_or, description)
SELECT m.id, 'Anneau Mineur', 150, 'Petit anneau enchanté'
FROM mages m WHERE m.username='gandalf' ON CONFLICT DO NOTHING;
INSERT INTO loots (mage_id, nom, valeur_or, description)
SELECT m.id, 'Palantír d''Orthanc', 999, 'Pierre voyante (artefact)'
FROM mages m WHERE m.username='saroumane' ON CONFLICT DO NOTHING;
