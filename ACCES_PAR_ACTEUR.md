# 📋 LISTE DES ACCÈS PAR ACTEUR - MIABEFINANCE

## 👤 CLIENT

### Dashboard

- **Dashboard Client** (`/dashboard-client`)
  - Vue d'ensemble de son compte
  - Statistiques personnelles (nombre de tontines, demandes en attente)
  - Liste des tontines disponibles avec bouton "Demander adhésion"
  - Liste de "Mes Tontines" (tontines auxquelles il participe)

### Pages Accessibles

#### Transactions

- **Créer une transaction** (`/transaction/new`)

  - Effectuer des dépôts
  - Effectuer des retraits

- **Voir détails transaction** (`/transaction/:transactionId/view`)
  - Consulter l'historique de ses transactions
  - Voir les détails d'une transaction spécifique

#### Prêts

- **Voir détails prêt** (`/pret/:pretId/view`)
  - Consulter les détails de ses prêts
  - Voir le statut de remboursement

#### Tontines

- **Voir détails tontine** (`/tontine/:tontineId/view`)
  - Consulter les détails d'une tontine
  - Voir les participants
  - Voir le calendrier de cotisations

### Actions Disponibles

✅ Demander l'adhésion à une tontine (via dashboard)
✅ Consulter ses tontines actives
✅ Effectuer des transactions (dépôts/retraits)
✅ Consulter l'historique de ses transactions
✅ Voir ses prêts et leur statut

### Limitations

❌ Ne peut pas créer de tontine
❌ Ne peut pas gérer d'autres clients
❌ Ne peut pas approuver/rejeter des demandes
❌ Ne peut pas accéder aux fonctions d'administration

---

## 👨‍💼 AGENT

### Sidebar Navigation

- **Accueil** (`/dashboard-agent`)
- **Gérer les clients** (`/client`)
- **Voir les tontines** (`/tontine`)
- **Gérer les prêts** (`/pret`)
- **Rapports financiers** (`/rapports`)

### Dashboard

- **Dashboard Agent** (`/dashboard-agent`)
  - Statistiques : Clients attribués, Prêts en attente, Demandes d'adhésion, Tontines actives
  - Onglet "Demandes de prêt" avec actions Approuver/Rejeter
  - Onglet "Demandes d'adhésion" avec actions Approuver/Rejeter
  - Onglet "Demandes de suppression"
  - Section "Mes Tontines" avec accès rapide aux détails
  - Actions rapides : Nouveau dépôt, Retrait, Ajouter client

### Pages Accessibles

#### Gestion des Clients

- **Liste des clients** (`/client`)

  - Voir tous les clients qui lui sont attribués
  - Rechercher et filtrer les clients
  - Bouton retour vers dashboard

- **Créer un client** (`/client/new`)

  - Formulaire de création de client
  - Attribution automatique de l'agent connecté

- **Modifier un client** (`/client/:clientId/edit`)

  - Éditer les informations d'un client

- **Voir détails client** (`/client/:clientId/view`)
  - Consulter toutes les informations du client
  - Voir l'historique des transactions
  - Voir les tontines du client

#### Gestion des Tontines

- **Liste des tontines** (`/tontine`)

  - Voir toutes les tontines
  - Bouton retour vers dashboard

- **Créer une tontine** (`/tontine/new`)

  - Formulaire de création
  - Statut automatiquement défini sur ACTIVE
  - Exemple de format code: TONT-2024-AB

- **Modifier une tontine** (`/tontine/:tontineId/edit`)

  - Éditer les paramètres d'une tontine

- **Voir détails tontine** (`/tontine/:tontineId/view`)
  - Consulter toutes les informations
  - Voir la liste des participants
  - Sidebar présent pour navigation facile
  - Bouton retour

#### Gestion des Prêts

- **Liste des prêts** (`/pret`)

  - Voir tous les prêts à traiter
  - Bouton retour vers dashboard

- **Créer un prêt** (`/pret/new`)
  - Formulaire de création de prêt

#### Demandes d'Adhésion

- **Liste des demandes** (`/demande-adhesion`)

  - Voir toutes les demandes d'adhésion aux tontines
  - Filtrer par statut (EN_ATTENTE, APPROUVEE, REJETEE)
  - Colonnes: Client, Prénoms, Tontine, Date, Statut, Actions
  - Actions: Approuver/Rejeter
  - Sidebar présent
  - Bouton retour
  - **PAS DE COLONNE ID**

- **Voir détails demande** (`/demande-adhesion/:demandeAdhesionId/view`)
  - Consulter les détails d'une demande spécifique

#### Transactions

- **Liste des transactions** (`/transaction`)

  - Voir toutes les transactions des clients

- **Créer une transaction** (`/transaction/new`)

  - Effectuer des dépôts pour les clients
  - Effectuer des retraits pour les clients

- **Voir détails transaction** (`/transaction/:transactionId/view`)
  - Consulter les détails d'une transaction

#### Rapports

- **Rapports financiers** (`/rapports`)
  - Générer des rapports d'activité
  - Voir les statistiques

### Actions Disponibles

✅ Créer et gérer des clients (attribution automatique)
✅ Créer et gérer des tontines
✅ Approuver/Rejeter les demandes d'adhésion
✅ Approuver/Rejeter les demandes de prêt
✅ Gérer les transactions (dépôts/retraits)
✅ Voir et gérer les prêts
✅ Générer des rapports
✅ Demander la suppression d'une tontine

### Limitations

❌ Ne peut pas gérer les agences
❌ Ne peut pas gérer d'autres agents
❌ Ne peut pas approuver les demandes de suppression (rôle du gérant)
❌ Ne peut pas modifier les paramètres système

---

## 👔 GÉRANT

### Sidebar Navigation

- **Accueil** (`/dashboard-gerant`)
- **Gérer les agences** (`/agence`)
- **Voir les agents** (`/agent`)
- **Rapports financiers** (`/rapport`)

### Dashboard

- **Dashboard Gérant** (`/dashboard-gerant`)
  - Statistiques : Total Tontines, Total Agents, Total Clients, Total Agences
  - Onglet "Demandes de suppression" avec actions Approuver/Rejeter
  - Onglet "Demandes de modification"
  - Onglet "Demandes de désactivation"
  - Vue d'ensemble de toute l'organisation

### Pages Accessibles

#### Gestion des Agences

- **Liste des agences** (`/agence`)

  - Voir toutes les agences de l'organisation
  - Navigation cliquable depuis dashboard

- **Créer une agence** (`/agence/new`)

  - Formulaire de création d'agence

- **Modifier une agence** (`/agence/:agenceId/edit`)

  - Éditer les informations d'une agence

- **Voir détails agence** (`/agence/:agenceId/view`)
  - Consulter toutes les informations
  - Voir les agents de l'agence
  - Voir les statistiques de l'agence

#### Gestion des Agents

- **Liste des agents** (`/agent`)

  - Voir tous les agents de l'organisation
  - Navigation cliquable depuis dashboard

- **Créer un agent** (`/agent/new`)

  - Formulaire de création d'agent
  - Assigner à une agence

- **Modifier un agent** (`/agent/:agentId/edit`)

  - Éditer les informations d'un agent

- **Voir détails agent** (`/agent/:agentId/view`)
  - Consulter toutes les informations
  - Voir les clients gérés par l'agent
  - Voir les statistiques de performance

#### Demandes d'Adhésion

- **Liste des demandes** (`/demande-adhesion`)

  - Voir toutes les demandes d'adhésion (supervision)
  - Filtrer par statut

- **Voir détails demande** (`/demande-adhesion/:demandeAdhesionId/view`)
  - Consulter les détails d'une demande

#### Gérants

- **Liste des gérants** (`/gerant`)

  - Voir tous les gérants

- **Créer un gérant** (`/gerant/new`)

  - Formulaire de création (si autorisé)

- **Voir détails gérant** (`/gerant/:gerantId/view`)
  - Consulter les informations d'un gérant

#### Rapports

- **Rapports financiers** (`/rapport`)
  - Générer des rapports globaux
  - Rapports par agence
  - Rapports par agent
  - Statistiques de performance

### Actions Disponibles

✅ Créer et gérer les agences
✅ Créer et gérer les agents
✅ Voir toutes les tontines (via navigation dashboard)
✅ Voir tous les clients (via navigation dashboard)
✅ Approuver/Rejeter les demandes de suppression de tontines
✅ Approuver/Rejeter les demandes de modification de tontines
✅ Approuver/Rejeter les demandes de désactivation de clients
✅ Superviser les demandes d'adhésion
✅ Générer des rapports globaux
✅ Vue d'ensemble complète de l'organisation

### Limitations

❌ Ne peut pas modifier les gérants (sauf si ADMIN)
❌ Ne peut pas accéder aux fonctions d'administration système

---

## 🔐 ADMIN

### Pages Accessibles

- **Modifier un gérant** (`/gerant/:gerantId/edit`) - ADMIN uniquement
- **Modifier une transaction** (`/transaction/:transactionId/edit`) - ADMIN uniquement
- **Modifier un prêt** (`/pret/:pretId/edit`) - ADMIN uniquement
- Accès complet à toutes les fonctionnalités de l'application

---

## 📊 RÉSUMÉ DES ACCÈS

| Fonctionnalité              | CLIENT | AGENT | GÉRANT | ADMIN |
| --------------------------- | ------ | ----- | ------ | ----- |
| Dashboard personnel         | ✅     | ✅    | ✅     | ✅    |
| Demander adhésion tontine   | ✅     | ❌    | ❌     | ❌    |
| Créer/Gérer clients         | ❌     | ✅    | ❌     | ✅    |
| Créer/Gérer tontines        | ❌     | ✅    | ❌     | ✅    |
| Gérer prêts                 | ❌     | ✅    | ❌     | ✅    |
| Approuver demandes adhésion | ❌     | ✅    | ✅     | ✅    |
| Créer/Gérer agences         | ❌     | ❌    | ✅     | ✅    |
| Créer/Gérer agents          | ❌     | ❌    | ✅     | ✅    |
| Approuver suppressions      | ❌     | ❌    | ✅     | ✅    |
| Rapports financiers         | ❌     | ✅    | ✅     | ✅    |
| Transactions (propres)      | ✅     | ✅    | ❌     | ✅    |
| Voir détails tontine        | ✅     | ✅    | ✅     | ✅    |
| Modifier paramètres système | ❌     | ❌    | ❌     | ✅    |

---

## 🎨 NAVIGATION PAR ACTEUR

### CLIENT

- Navigation simple via dashboard
- Pas de sidebar
- Accès direct aux tontines disponibles
- Boutons d'action dans le dashboard

### AGENT

- **Sidebar complet** sur toutes les pages
- **Bouton retour** sur chaque page
- Navigation fluide entre les fonctionnalités
- Accès rapide depuis le dashboard
- **Tableaux sans colonnes ID** pour plus de clarté

### GÉRANT

- **Sidebar complet** sur toutes les pages
- Navigation par cartes cliquables dans le dashboard
- Vue d'ensemble organisationnelle
- Supervision de toutes les activités

---

## 📝 NOTES IMPORTANTES

### Attributions Automatiques

- **Client créé par agent** → Attribué automatiquement à l'agent connecté
- **Tontine créée** → Statut ACTIVE automatiquement

### Demandes d'Adhésion

- Client demande → Agent approuve/rejette
- Visible dans dashboard agent (onglet dédié)
- Filtrage par statut disponible

### Boutons et Navigation

- Bouton retour présent sur toutes les pages agent
- Sidebar agent présent sur toutes les pages de gestion
- Cartes cliquables dans tous les dashboards
- Navigation intuitive et cohérente

### Format et Exemples

- Code tontine : **TONT-2024-AB** (exemple fourni dans formulaire)
- Numéro compte client : Généré automatiquement
