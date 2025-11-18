-- Script de test pour vérifier les données utilisateurs
-- Exécutez ce script dans votre client PostgreSQL

-- Vérifier la structure de la table jhi_user
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_name = 'jhi_user'
ORDER BY ordinal_position;

-- Vérifier les utilisateurs existants
SELECT id, login, first_name, last_name, email, activated, lang_key
FROM jhi_user
LIMIT 10;

-- Compter le nombre total d'utilisateurs
SELECT COUNT(*) as total_users FROM jhi_user;
