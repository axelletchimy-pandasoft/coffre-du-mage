-- =====================================================================
--  Schéma de la base "coffre" — v3 : auth déléguée à Keycloak.
--  Les UUID des mages sont FIXES et correspondent au "sub" Keycloak.
--  La colonne password est supprimée — Keycloak gère les credentials.
--
--  Pour repartir d'une base propre :  docker compose down -v && docker compose up -d
-- =====================================================================
CREATE TABLE IF NOT EXISTS mages (
    id          UUID         PRIMARY KEY,             -- = sub Keycloak
    username    VARCHAR(40)  NOT NULL UNIQUE,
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

-- UUID FIXES = ceux des users Keycloak (realm-coffre-du-mage.json)
INSERT INTO mages (id, username, role) VALUES
  ('11111111-1111-1111-1111-111111111111', 'gandalf',   'MAGE'),
  ('22222222-2222-2222-2222-222222222222', 'saroumane', 'MAGE'),
  ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'archimage', 'ADMIN')
ON CONFLICT (id) DO NOTHING;

INSERT INTO loots (mage_id, nom, valeur_or, description) VALUES
  ('11111111-1111-1111-1111-111111111111', 'Bâton de Maïar',     420, 'Bâton de combat de Mithrandir'),
  ('11111111-1111-1111-1111-111111111111', 'Anneau Mineur',      150, 'Petit anneau enchanté'),
  ('22222222-2222-2222-2222-222222222222', 'Palantír d''Orthanc', 999, 'Pierre voyante (artefact)')
ON CONFLICT DO NOTHING;
