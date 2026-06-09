-- =====================================================================
--  Schéma de la base "coffre" — créé automatiquement par docker-compose.
--  v0 : les mots de passe sont stockés EN CLAIR (faille intentionnelle).
-- =====================================================================
CREATE TABLE IF NOT EXISTS mages (
    id          UUID         DEFAULT gen_random_uuid() PRIMARY KEY,
    username    VARCHAR(40)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,     -- v0 : EN CLAIR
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

-- Données de démo (mots de passe en clair, à pirater au Bloc 1)
INSERT INTO mages (username, password, role) VALUES
  ('gandalf',   'mithrandir', 'MAGE'),
  ('saroumane', 'palantir',   'MAGE'),
  ('archimage', 'admin42',    'ADMIN')
ON CONFLICT (username) DO NOTHING;

-- Quelques loots de démo, rattachés à gandalf et saroumane
INSERT INTO loots (mage_id, nom, valeur_or, description)
SELECT m.id, 'Bâton de Maïar',    420, 'Bâton de combat de Mithrandir'
FROM mages m WHERE m.username = 'gandalf'
ON CONFLICT DO NOTHING;
INSERT INTO loots (mage_id, nom, valeur_or, description)
SELECT m.id, 'Anneau Mineur',     150, 'Petit anneau enchanté'
FROM mages m WHERE m.username = 'gandalf'
ON CONFLICT DO NOTHING;
INSERT INTO loots (mage_id, nom, valeur_or, description)
SELECT m.id, 'Palantír d''Orthanc', 999, 'Pierre voyante (artefact)'
FROM mages m WHERE m.username = 'saroumane'
ON CONFLICT DO NOTHING;
