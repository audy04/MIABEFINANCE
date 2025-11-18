# Frontend-Backend Conformity Guide

## Schéma des Entités Principales

### Agent

- **Champs**: id, nom, prenoms, telephone, email, adresse, situationMatrimoniale, lieuNaissance, dateNaissance
- **Relations**: user (OneToOne), agence (ManyToOne), clients (OneToMany)
- **Endpoints**:
  - GET `/api/agents` - Liste tous les agents
  - GET `/api/agents/{id}` - Détails d'un agent
  - POST `/api/agents` - Créer un agent
  - PUT `/api/agents/{id}` - Mettre à jour un agent
  - DELETE `/api/agents/{id}` - Supprimer un agent
  - GET `/api/agent/dashboard/{agentId}` - Dashboard agent
  - GET `/api/agent/demandes-pret/{agentId}` - Demandes de prêt
  - GET `/api/agent/tontines?agentId=X` - Tontines de l'agent

### Client

- **Champs**: id, nom, prenoms, telephone, email, solde, adresse, numeroCompte (6 chars, unique), actif (boolean)
- **Relations**: user (OneToOne), tontines (ManyToMany), agent (ManyToOne), prets (OneToMany)
- **Endpoints**:
  - GET `/api/clients` - Liste tous les clients
  - GET `/api/clients/{id}` - Détails d'un client
  - POST `/api/clients` - Créer un client
  - PUT `/api/clients/{id}` - Mettre à jour un client
  - DELETE `/api/clients/{id}` - Supprimer un client
  - GET `/api/client/dashboard` - Dashboard client (avec user connecté)
  - POST `/api/client/{clientId}/tontines/{tontineId}/demande-adhesion` - Demande d'adhésion

### Gérant

- **Champs**: id, nom, prenoms, email, telephone
- **Relations**: user (OneToOne), agences (OneToMany)
- **Endpoints**:
  - GET `/api/gerants` - Liste tous les gérants
  - GET `/api/gerants/{id}` - Détails d'un gérant
  - POST `/api/gerants` - Créer un gérant
  - PUT `/api/gerants/{id}` - Mettre à jour un gérant
  - DELETE `/api/gerants/{id}` - Supprimer un gérant
  - GET `/api/gerant/tontines` - Toutes les tontines
  - GET `/api/gerant/agents` - Tous les agents
  - GET `/api/gerant/clients` - Tous les clients
  - GET `/api/gerant/agences` - Toutes les agences
  - GET `/api/gerant/demandes-suppression` - Demandes de suppression
  - GET `/api/gerant/demandes-modification` - Demandes de modification
  - GET `/api/gerant/demandes-desactivation` - Demandes de désactivation

### Tontine

- **Champs**: id, nom, montantPeriodique, dateDebut, dateFin, frequenceReunion, actif, nombreMaxParticipants
- **Relations**: agence (ManyToOne), clients (ManyToMany), transactions (OneToMany)
- **Endpoints**:
  - GET `/api/tontines` - Liste toutes les tontines
  - GET `/api/tontines/{id}` - Détails d'une tontine
  - POST `/api/tontines` - Créer une tontine
  - PUT `/api/tontines/{id}` - Mettre à jour une tontine
  - DELETE `/api/tontines/{id}` - Supprimer une tontine
  - GET `/api/agent/tontines/{tontineId}/details` - Détails avec participants

### Prêt

- **Champs**: id, montant, duree, tauxInteret, statut, dateApprobation, dateRemboursement, justification
- **Relations**: client (ManyToOne), agent (ManyToOne)
- **Endpoints**:
  - GET `/api/prets` - Liste tous les prêts
  - GET `/api/prets/{id}` - Détails d'un prêt
  - POST `/api/prets` - Créer un prêt
  - PUT `/api/prets/{id}` - Mettre à jour un prêt
  - DELETE `/api/prets/{id}` - Supprimer un prêt

### Agence

- **Champs**: id, nom, adresse, telephone
- **Relations**: gerant (ManyToOne), agents (OneToMany), tontines (OneToMany)
- **Endpoints**:
  - GET `/api/agences` - Liste toutes les agences
  - GET `/api/agences/{id}` - Détails d'une agence
  - POST `/api/agences` - Créer une agence
  - PUT `/api/agences/{id}` - Mettre à jour une agence
  - DELETE `/api/agences/{id}` - Supprimer une agence
  - POST `/api/gerant/agences` - Créer agence (par gérant)

## Pages à Mettre à Jour

### Pages Agent

1. ✅ `app/Dashboard/agent-dashboard.vue` - FAIT
2. `app/entities/agent/agent.vue` - Liste des agents
3. `app/entities/agent/agent-details.vue` - Détails agent
4. `app/entities/agent/agent-update.vue` - Formulaire création/édition

### Pages Client

1. ✅ `app/Dashboard/client-dashboard.vue` - FAIT
2. `app/entities/client/client.vue` - Liste des clients
3. `app/entities/client/client-details.vue` - Détails client
4. `app/entities/client/client-update.vue` - Formulaire création/édition

### Pages Gérant

1. ✅ `app/Dashboard/gerant-dashboard.vue` - FAIT
2. `app/entities/gerant/gerant.vue` - Liste des gérants
3. `app/entities/gerant/gerant-details.vue` - Détails gérant
4. `app/entities/gerant/gerant-update.vue` - Formulaire création/édition

### Pages Communes Importantes

1. `app/entities/tontine/tontine.vue` - Liste des tontines
2. `app/entities/tontine/tontine-details.vue` - Détails tontine
3. `app/entities/tontine/tontine-update.vue` - Formulaire tontine
4. `app/entities/pret/pret.vue` - Liste des prêts
5. `app/entities/pret/pret-details.vue` - Détails prêt
6. `app/entities/pret/pret-update.vue` - Formulaire prêt
7. `app/entities/agence/agence.vue` - Liste des agences
8. `app/entities/agence/agence-details.vue` - Détails agence
9. `app/entities/agence/agence-update.vue` - Formulaire agence
10. `app/entities/transaction/transaction.vue` - Liste des transactions
11. `app/entities/transaction/transaction-details.vue` - Détails transaction
12. `app/entities/transaction/transaction-update.vue` - Formulaire transaction

## Points Critiques

### Création de Client

- Doit générer automatiquement `numeroCompte` (6 caractères)
- Champ `actif` par défaut à `true`
- `solde` par défaut à 0

### Création d'Agent

- Associer à une agence obligatoirement
- Lier au User créé

### Création de Tontine

- `nombreMaxParticipants` avec valeur par défaut 10
- `actif` par défaut à `true`
- Lier à une agence

### Gestion des Demandes

- DemandeAdhesion (client -> tontine)
- DemandeSuppression (agent -> gérant, pour tontine)
- DemandeModificationTontine (agent -> gérant)
- DemandeDesactivationClient (agent -> gérant)

## Workflow Utilisateur

### Agent

1. Peut créer des clients
2. Peut gérer les prêts (approuver/rejeter)
3. Peut créer des demandes de modification/suppression
4. Peut voir les tontines de son agence

### Client

1. Peut voir ses tontines
2. Peut demander adhésion à une tontine
3. Peut voir ses prêts
4. Peut voir ses transactions

### Gérant

1. Peut tout voir (tontines, agents, clients, agences)
2. Peut approuver/rejeter les demandes
3. Peut créer des agences
4. Peut affecter des agents aux agences
