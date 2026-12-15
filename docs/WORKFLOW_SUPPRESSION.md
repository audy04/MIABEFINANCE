# Workflow de Demande de Suppression

## Vue d'ensemble

Le système de demande de suppression fonctionne de manière similaire au système de demande d'adhésion, avec une double validation (gérant et agent) avant la suppression définitive.

## Workflow complet

### 1. Demande initiale par l'agent

- L'agent clique sur le bouton "Supprimer" pour une tontine
- Une modal s'affiche pour saisir le motif de suppression
- La demande est envoyée au gérant avec :
  - `demandeSuppressionEnvoyee = true`
  - `dateDemandeSuppression = date du jour`
  - `motifDemandeSuppression = motif saisi`
  - `agentDemandeurSuppression = agent connecté`

**Endpoint**: `POST /api/tontines/{id}/demander-suppression?motif={motif}`

### 2. Validation par le gérant

Le gérant voit la demande dans son tableau de bord (onglet "Demandes de suppression")

#### Option A: Approbation

- Le gérant clique sur "Approuver"
- La tontine est marquée comme :
  - `suppressionApprouvee = true`
  - `dateTraitementSuppression = date du jour`
  - `gerantValidateur = gérant connecté`
- Une notification est envoyée à l'agent

**Endpoint**: `POST /api/tontines/{id}/approuver-suppression`

#### Option B: Refus

- Le gérant clique sur "Rejeter" et saisit un motif de refus
- La tontine est marquée comme :
  - `suppressionApprouvee = false`
  - `dateTraitementSuppression = date du jour`
  - `motifRefusSuppression = motif saisi`

**Endpoint**: `POST /api/tontines/{id}/refuser-suppression?motifRefus={motif}`

### 3. Validation finale par l'agent

Après approbation du gérant, l'agent voit la notification dans son tableau de bord (onglet "Suppressions approuvées")

- L'agent clique sur "Valider suppression"
- Une modal de confirmation finale s'affiche avec un avertissement
- Une fois confirmé :
  1. Un enregistrement est créé dans `HistoriqueSupression` avec tous les détails
  2. Les transactions liées sont supprimées
  3. Les demandes d'adhésion liées sont supprimées
  4. Les relations many-to-many sont nettoyées
  5. La tontine est supprimée définitivement

**Endpoint**: `POST /api/tontines/{id}/valider-suppression-agent`

## Entités créées

### HistoriqueSupression

Enregistre toutes les suppressions effectuées avec :

- `typeEntite`: Type d'entité supprimée (ex: "Tontine")
- `entiteId`: ID de l'entité avant suppression
- `nomEntite`: Nom de l'entité
- `detailsEntite`: Détails complets (montant, dates, agence, etc.)
- `motifSuppression`: Motif initial de la demande
- `dateDemandeSuppression`: Date de la demande initiale
- `dateValidationGerant`: Date d'approbation par le gérant
- `dateValidationAgent`: Date de validation finale par l'agent
- `dateSuppression`: Date effective de la suppression
- `agentDemandeur`: Agent qui a demandé la suppression
- `gerantValidateur`: Gérant qui a approuvé

## Endpoints REST

### Agent

- `POST /api/tontines/{id}/demander-suppression` - Demander la suppression
- `GET /api/tontines/suppressions-approuvees-en-attente` - Récupérer les suppressions approuvées
- `POST /api/tontines/{id}/valider-suppression-agent` - Valider définitivement la suppression

### Gérant

- `GET /api/tontines/demandes-suppression-en-attente` - Récupérer les demandes en attente
- `POST /api/tontines/{id}/approuver-suppression` - Approuver une demande
- `POST /api/tontines/{id}/refuser-suppression` - Rejeter une demande
- `GET /api/historique-supressions/all` - Récupérer l'historique complet

## Interface utilisateur

### Dashboard Agent

- **Onglet "Suppressions approuvées"**: Affiche les tontines approuvées par le gérant en attente de validation finale
- Champs affichés :
  - Nom de la tontine
  - Motif de la demande
  - Date de demande
  - Date d'approbation
  - Bouton "Valider suppression"

### Dashboard Gérant

- **Onglet "Demandes de suppression"**: Affiche les demandes en attente de validation
- **Onglet "Historique des suppressions"**: Affiche toutes les suppressions effectuées
- Champs de l'historique :
  - Type d'entité
  - Nom
  - Détails
  - Agent demandeur
  - Motif
  - Date de suppression

## Avantages du système

1. **Double validation** : Sécurité accrue avec validation gérant + agent
2. **Traçabilité complète** : Historique permanent de toutes les suppressions
3. **Flexibilité** : Le gérant peut refuser une demande de suppression
4. **Confirmation finale** : L'agent doit confirmer une dernière fois avant suppression
5. **Détails complets** : L'historique conserve tous les détails de l'entité supprimée

## Base de données

### Table créée: `historique_supression`

```sql
CREATE TABLE historique_supression (
    id BIGINT PRIMARY KEY,
    date_suppression DATE NOT NULL,
    type_entite VARCHAR(100) NOT NULL,
    entite_id BIGINT,
    nom_entite VARCHAR(255),
    details_entite VARCHAR(1000),
    motif_suppression VARCHAR(500),
    date_demande_suppression DATE,
    date_validation_gerant DATE,
    date_validation_agent DATE,
    agent_demandeur_id BIGINT,
    gerant_validateur_id BIGINT,
    FOREIGN KEY (agent_demandeur_id) REFERENCES agent(id),
    FOREIGN KEY (gerant_validateur_id) REFERENCES gerant(id)
);
```

### Champs ajoutés à la table `tontine`:

Ces champs existaient déjà dans votre système et ont été utilisés pour le workflow.

## Notes importantes

1. La suppression est **irréversible** une fois validée par l'agent
2. Toutes les données associées (transactions, adhésions) sont également supprimées
3. L'historique est conservé indéfiniment pour audit
4. Le système peut être étendu pour gérer d'autres types d'entités (Client, etc.)
