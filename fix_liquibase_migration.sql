-- Script pour corriger la migration Liquibase échouée

-- 1. Supprimer les verrous Liquibase
DELETE FROM databasechangeloglock WHERE id = 1;

-- 2. Supprimer l'entrée de la migration échouée
DELETE FROM databasechangelog
WHERE id = '20251114094507-1'
AND author = 'miabefinance';

-- 3. Vérifier si la colonne existe déjà et la supprimer si c'est le cas
-- (Cette commande ne génère pas d'erreur si la colonne n'existe pas)
ALTER TABLE tontine DROP COLUMN IF EXISTS nombre_participants_max;
ALTER TABLE tontine DROP COLUMN IF EXISTS nombre_participants_actuels;
ALTER TABLE tontine DROP COLUMN IF EXISTS regles_adhesion;
