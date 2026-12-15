-- La table demande_suppression créée par Liquibase ne correspondait pas à
-- l'entité Java (colonnes type_entite, entite_id, nom_entite, motif_demande,
-- motif_refus et gerant_id absentes) : toute lecture de cette table échouait.
-- Ajouts seulement, sans contrainte NOT NULL, pour ne pas toucher aux lignes existantes.
ALTER TABLE demande_suppression ADD COLUMN IF NOT EXISTS type_entite VARCHAR(255);
ALTER TABLE demande_suppression ADD COLUMN IF NOT EXISTS entite_id BIGINT;
ALTER TABLE demande_suppression ADD COLUMN IF NOT EXISTS nom_entite VARCHAR(255);
ALTER TABLE demande_suppression ADD COLUMN IF NOT EXISTS motif_demande VARCHAR(255);
ALTER TABLE demande_suppression ADD COLUMN IF NOT EXISTS motif_refus VARCHAR(255);
ALTER TABLE demande_suppression ADD COLUMN IF NOT EXISTS gerant_id BIGINT;
