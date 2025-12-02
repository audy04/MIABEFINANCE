-- ⚠️ SCRIPT DE SUPPRESSION COMPLÈTE DE TOUTES LES TONTINES ⚠️
-- Ce script supprime TOUTES les tontines et leurs dépendances
-- ATTENTION : Cette action est IRRÉVERSIBLE !
-- Date de création : 2025-12-02

-- Désactiver temporairement les contraintes de clés étrangères (si nécessaire)
SET CONSTRAINTS ALL DEFERRED;

-- Début de la transaction
BEGIN;

-- 1. Supprimer les statuts de paiement liés aux tontines
DELETE FROM statut_paiement_tontine WHERE tontine_id IN (SELECT id FROM tontine);
SELECT 'Statuts de paiement supprimés : ' || COUNT(*) FROM statut_paiement_tontine WHERE tontine_id IN (SELECT id FROM tontine);

-- 2. Supprimer les paiements liés aux tontines
DELETE FROM paiement WHERE tontine_id IN (SELECT id FROM tontine);
SELECT 'Paiements supprimés : ' || COUNT(*) FROM paiement WHERE tontine_id IN (SELECT id FROM tontine);

-- 3. Supprimer les transactions liées aux tontines
DELETE FROM transaction WHERE tontine_id IN (SELECT id FROM tontine);
SELECT 'Transactions supprimées : ' || COUNT(*) FROM transaction WHERE tontine_id IN (SELECT id FROM tontine);

-- 4. Supprimer les demandes de modification liées aux tontines
DELETE FROM demande_modification_tontine WHERE tontine_id IN (SELECT id FROM tontine);
SELECT 'Demandes de modification supprimées : ' || COUNT(*) FROM demande_modification_tontine WHERE tontine_id IN (SELECT id FROM tontine);

-- 5. Supprimer les demandes d'adhésion liées aux tontines
DELETE FROM demande_adhesion WHERE tontine_id IN (SELECT id FROM tontine);
SELECT 'Demandes d''adhésion supprimées : ' || COUNT(*) FROM demande_adhesion WHERE tontine_id IN (SELECT id FROM tontine);

-- 6. Supprimer les relations many-to-many Client <-> Tontine
DELETE FROM rel_tontine__clients WHERE tontine_id IN (SELECT id FROM tontine);
SELECT 'Relations Client-Tontine supprimées : ' || COUNT(*) FROM rel_tontine__clients WHERE tontine_id IN (SELECT id FROM tontine);

-- 7. Supprimer l'historique des suppressions (optionnel - garde la traçabilité)
-- DELETE FROM historique_supression WHERE type_entite = 'Tontine';

-- 8. Compter le nombre de tontines avant suppression
SELECT 'Nombre de tontines à supprimer : ' || COUNT(*) FROM tontine;

-- 9. SUPPRESSION FINALE DE TOUTES LES TONTINES
DELETE FROM tontine;

-- Vérification finale
SELECT 'Tontines restantes : ' || COUNT(*) FROM tontine;

-- Si tout est OK, valider la transaction
COMMIT;

-- Si vous voulez annuler, décommentez la ligne suivante :
-- ROLLBACK;

-- Réactiver les contraintes
SET CONSTRAINTS ALL IMMEDIATE;

-- Message de confirmation
SELECT 'SUPPRESSION TERMINÉE - Toutes les tontines ont été supprimées' AS status;
