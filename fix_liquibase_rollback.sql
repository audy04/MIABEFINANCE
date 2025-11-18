-- Script pour corriger l'échec de migration Liquibase
-- Exécutez ce script dans votre base de données PostgreSQL

-- 1. Supprimer le verrou Liquibase si nécessaire
DELETE FROM databasechangeloglock WHERE locked = true;

-- 2. Supprimer le changeset échoué de la table DATABASECHANGELOG
DELETE FROM databasechangelog
WHERE id = '20251115100000-1'
  AND filename = 'config/liquibase/changelog/20251115100000_added_columns_client.xml';

-- 3. Supprimer la colonne numero_compte si elle a été partiellement ajoutée
ALTER TABLE client DROP COLUMN IF EXISTS numero_compte;

-- 4. Vérifier que la colonne actif n'existe pas déjà
-- Si elle existe avec le bon type, on la garde, sinon on la supprime aussi
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'client'
        AND column_name = 'actif'
        AND data_type != 'boolean'
    ) THEN
        ALTER TABLE client DROP COLUMN actif;
    END IF;
END $$;

-- 5. Afficher les changesets restants pour vérification
SELECT id, author, filename, dateexecuted, orderexecuted, exectype, md5sum
FROM databasechangelog
ORDER BY orderexecuted DESC
LIMIT 20;
