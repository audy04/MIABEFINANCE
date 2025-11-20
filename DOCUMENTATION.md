# DOCUMENTATION PROJET MIABEFINANCE

## Table des matières

1. [Vue d'ensemble](#vue-densemble)
2. [Structure du projet](#structure-du-projet)
3. [Architecture technique](#architecture-technique)
4. [Modèle de données](#modèle-de-données)
5. [API REST - Endpoints](#api-rest---endpoints)
6. [Sécurité et rôles](#sécurité-et-rôles)
7. [Workflows métier](#workflows-métier)

---

## Vue d'ensemble

**MIABEFINANCE** est une application de gestion de microfinance permettant la gestion de tontines, prêts, clients et transactions financières.

### Technologies utilisées

**Backend:**

- Java 17
- Spring Boot 3.4.5
- Spring Security (JWT)
- JPA/Hibernate
- PostgreSQL
- Liquibase (migrations)
- MapStruct (mappeurs)
- Elasticsearch

**Frontend:**

- Vue.js 3
- TypeScript
- Bootstrap Vue
- Axios
- Vite

**Build & Outils:**

- Maven
- JHipster
- Node.js 22.x
- NPM

---

## Structure du projet

```
MIABEFINANCE/
│
├── src/
│   ├── main/
│   │   ├── java/com/memoire/miabefinance/
│   │   │   ├── config/              # Configuration Spring
│   │   │   │   ├── SecurityConfiguration.java
│   │   │   │   ├── WebConfigurer.java
│   │   │   │   ├── DatabaseConfiguration.java
│   │   │   │   └── AsyncConfiguration.java
│   │   │   │
│   │   │   ├── domain/              # Entités JPA
│   │   │   │   ├── User.java
│   │   │   │   ├── Client.java
│   │   │   │   ├── Agent.java
│   │   │   │   ├── Gerant.java
│   │   │   │   ├── Agence.java
│   │   │   │   ├── Tontine.java
│   │   │   │   ├── Pret.java
│   │   │   │   ├── DemandeAdhesion.java
│   │   │   │   ├── Transaction.java
│   │   │   │   └── enumeration/     # Énumérations
│   │   │   │
│   │   │   ├── repository/          # Repositories Spring Data JPA
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── ClientRepository.java
│   │   │   │   ├── AgentRepository.java
│   │   │   │   ├── TontineRepository.java
│   │   │   │   └── ...
│   │   │   │
│   │   │   ├── service/             # Services métier
│   │   │   │   ├── UserService.java
│   │   │   │   ├── ClientService.java
│   │   │   │   ├── AgentTontineService.java
│   │   │   │   ├── ClientDashboardService.java
│   │   │   │   ├── GerantDashboardService.java
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   │   ├── UserDTO.java
│   │   │   │   │   ├── ClientDTO.java
│   │   │   │   │   ├── TontineDTO.java
│   │   │   │   │   └── ...
│   │   │   │   └── mapper/          # MapStruct mappers
│   │   │   │       ├── UserMapper.java
│   │   │   │       ├── ClientMapper.java
│   │   │   │       └── ...
│   │   │   │
│   │   │   ├── web/                 # Contrôleurs REST
│   │   │   │   └── rest/
│   │   │   │       ├── AccountResource.java
│   │   │   │       ├── UserResource.java
│   │   │   │       ├── ClientResource.java
│   │   │   │       ├── TontineResource.java
│   │   │   │       ├── PretResource.java
│   │   │   │       ├── AgentDashboardCompleteResource.java
│   │   │   │       ├── GerantDashboardCompleteResource.java
│   │   │   │       └── ...
│   │   │   │
│   │   │   └── security/            # Configuration sécurité
│   │   │       ├── jwt/
│   │   │       ├── SecurityUtils.java
│   │   │       └── AuthoritiesConstants.java
│   │   │
│   │   ├── resources/
│   │   │   ├── config/
│   │   │   │   ├── liquibase/       # Scripts de migration DB
│   │   │   │   │   ├── master.xml
│   │   │   │   │   └── changelog/
│   │   │   │   └── application.yml  # Configuration application
│   │   │   └── static/              # Ressources statiques (build frontend)
│   │   │
│   │   └── webapp/                  # Code source Vue.js
│   │       └── app/
│   │           ├── main.ts
│   │           ├── router/          # Routes Vue Router
│   │           ├── entities/        # Pages CRUD entités
│   │           │   ├── client/
│   │           │   ├── agent/
│   │           │   ├── tontine/
│   │           │   ├── pret/
│   │           │   └── demande-adhesion/
│   │           ├── Dashboard/       # Dashboards
│   │           │   ├── client-dashboard.vue
│   │           │   ├── agent-dashboard.vue
│   │           │   └── gerant-dashboard.vue
│   │           ├── Sidebar/         # Menus latéraux
│   │           │   ├── sidebar-client.vue
│   │           │   ├── sidebar-agent.vue
│   │           │   └── sidebar-gerant.vue
│   │           └── shared/          # Composants partagés
│   │
│   └── test/                        # Tests unitaires et d'intégration
│
├── pom.xml                          # Configuration Maven
├── package.json                     # Configuration NPM
├── vite.config.mts                  # Configuration Vite
└── tsconfig.json                    # Configuration TypeScript
```

### Description des dossiers principaux

#### Backend (Java)

| Dossier             | Description          | Responsabilité                         |
| ------------------- | -------------------- | -------------------------------------- |
| **config/**         | Configuration Spring | Sécurité, CORS, Database, Cache, Async |
| **domain/**         | Entités JPA          | Modèle de données, relations ORM       |
| **repository/**     | Repositories         | Accès aux données, requêtes JPA        |
| **service/**        | Services métier      | Logique métier, transactions           |
| **service/dto/**    | DTOs                 | Objets de transfert vers le client     |
| **service/mapper/** | Mappers              | Conversion Entity ↔ DTO (MapStruct)   |
| **web/rest/**       | Contrôleurs REST     | Endpoints API, validation              |
| **security/**       | Sécurité             | JWT, authentification, autorisation    |

#### Frontend (Vue.js)

| Dossier        | Description        | Responsabilité                            |
| -------------- | ------------------ | ----------------------------------------- |
| **router/**    | Routes             | Navigation, guards, lazy loading          |
| **entities/**  | Pages CRUD         | Gestion des entités (listes, formulaires) |
| **Dashboard/** | Dashboards         | Vues d'ensemble par rôle                  |
| **Sidebar/**   | Menus              | Navigation contextualisée par rôle        |
| **shared/**    | Composants communs | Composants réutilisables, modèles         |
| **store/**     | État global        | Pinia store (authentification, user)      |

#### Resources

| Dossier               | Description                                          |
| --------------------- | ---------------------------------------------------- |
| **config/liquibase/** | Scripts de migration de base de données (versioning) |
| **static/**           | Fichiers statiques générés (build frontend)          |
| **i18n/**             | Fichiers de traduction (internationalisation)        |

---

## Architecture technique

### Architecture 3-tiers

```
┌─────────────────────────────────────────┐
│         FRONTEND (Vue.js)               │
│  - Components Vue                       │
│  - Router                               │
│  - Axios (HTTP Client)                  │
└────────────┬────────────────────────────┘
             │ HTTP/REST (JSON)
             │ Authentication: JWT Bearer Token
┌────────────▼────────────────────────────┐
│      BACKEND (Spring Boot)              │
│  ┌─────────────────────────────────┐   │
│  │   REST Controllers              │   │
│  │   (@RestController)             │   │
│  └──────────┬──────────────────────┘   │
│             │                           │
│  ┌──────────▼──────────────────────┐   │
│  │   Services (@Service)           │   │
│  │   - Logique métier              │   │
│  │   - @Transactional              │   │
│  └──────────┬──────────────────────┘   │
│             │                           │
│  ┌──────────▼──────────────────────┐   │
│  │   Repositories                  │   │
│  │   (Spring Data JPA)             │   │
│  └──────────┬──────────────────────┘   │
└─────────────┼───────────────────────────┘
              │ JPA/Hibernate
┌─────────────▼───────────────────────────┐
│       DATABASE (PostgreSQL)             │
│  - Tables                               │
│  - Contraintes                          │
│  - Indexes                              │
└─────────────────────────────────────────┘
```

### Sécurité

```
Client Request
     │
     ▼
┌─────────────────────┐
│  JWT Filter         │ → Valide le token JWT
└──────┬──────────────┘
       │ Token valide
       ▼
┌─────────────────────┐
│  Security Context   │ → Stocke l'utilisateur authentifié
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│  @PreAuthorize      │ → Vérifie les rôles (ROLE_AGENT, etc.)
└──────┬──────────────┘
       │ Autorisé
       ▼
   Controller Method
```

---

## Modèle de données

### Entités principales

#### User (Utilisateur système)

```java
- id: Long
- login: String (unique)
- password: String (crypté)
- email: String
- activated: Boolean
- authorities: Set<Authority>
```

#### Client

```java
- id: Long
- nom: String
- prenoms: String
- telephone: String
- email: String
- numeroCompte: String (auto-généré)
- solde: BigDecimal
- actif: Boolean
- user: User (OneToOne)
- agent: Agent (ManyToOne)
- tontines: Set<Tontine> (ManyToMany)
- prets: Set<Pret> (OneToMany)
```

#### Agent

```java
- id: Long
- nom: String
- prenoms: String
- telephone: String
- email: String
- dateNaissance: LocalDate
- lieuNaissance: String
- user: User (OneToOne)
- agence: Agence (ManyToOne)
- clients: Set<Client> (OneToMany)
- prets: Set<Pret> (OneToMany)
```

#### Gerant

```java
- id: Long
- nom: String
- prenoms: String
- telephone: String
- email: String
- user: User (OneToOne)
- agences: Set<Agence> (OneToMany)
```

#### Agence

```java
- id: Long
- nom: String
- codeAgence: String (unique)
- localisation: String
- ville: String
- contact: String
- gerant: Gerant (ManyToOne)
- agents: Set<Agent> (OneToMany)
- tontines: Set<Tontine> (OneToMany)
```

#### Tontine

```java
- id: Long
- codeTontine: String (unique)
- nom: String
- description: String
- montantCotisation: BigDecimal
- frequence: Frequence (ENUM)
- dateDebut: LocalDate
- dateFin: LocalDate
- statut: StatutTontine (ENUM)
- nombreMaxParticipants: Integer
- agence: Agence (ManyToOne)
- clients: Set<Client> (ManyToMany)
- demandeSuppressionEnvoyee: Boolean
- dateDemandeSuppression: LocalDate
- motifDemandeSuppression: String
- suppressionApprouvee: Boolean
- agentDemandeurSuppression: Agent
```

#### Pret

```java
- id: Long
- montant: BigDecimal
- duree: Integer (mois)
- tauxInteret: BigDecimal
- dateDebut: LocalDate
- dateFin: LocalDate
- statut: StatutPret (ENUM)
- garantNom: String
- garantContact: String
- pieceIdentite: String (Base64)
- justificatifRevenu: String (Base64)
- client: Client (ManyToOne)
- agent: Agent (ManyToOne)
```

#### DemandeAdhesion

```java
- id: Long
- dateDemande: LocalDate
- dateTraitement: LocalDate
- statut: StatutDemande (ENUM)
- justificatif: String
- client: Client (ManyToOne)
- tontine: Tontine (ManyToOne)
- agentTraitant: Agent (ManyToOne)
- demandeSuppressionEnvoyee: Boolean
- dateDemandeSuppression: LocalDate
- suppressionApprouvee: Boolean
- agentDemandeurSuppression: Agent
```

#### Transaction

```java
- id: Long
- type: TypeTransaction (ENUM)
- montant: BigDecimal
- dateTransaction: Instant
- description: String
- client: Client (ManyToOne)
- tontine: Tontine (ManyToOne)
```

### Énumérations

```java
// Fréquence de cotisation
enum Frequence {
  QUOTIDIENNE,
  HEBDOMADAIRE,
  MENSUELLE,
  TRIMESTRIELLE,
}

// Statut de tontine
enum StatutTontine {
  OUVERTE,
  EN_COURS,
  TERMINEE,
  ANNULEE,
}

// Statut de prêt
enum StatutPret {
  EN_ATTENTE,
  APPROUVE,
  REJETE,
  EN_COURS,
  REMBOURSE,
  EN_DEFAUT,
}

// Statut de demande
enum StatutDemande {
  EN_ATTENTE,
  APPROUVEE,
  REJETEE,
}

// Type de transaction
enum TypeTransaction {
  DEPOT,
  RETRAIT,
  COTISATION,
  PAIEMENT_PRET,
  VERSEMENT_TONTINE,
}

```

### Relations clés

```
User (1) ←→ (1) Client/Agent/Gerant
Gerant (1) ←→ (N) Agence
Agence (1) ←→ (N) Agent
Agence (1) ←→ (N) Tontine
Agent (1) ←→ (N) Client
Client (N) ←→ (M) Tontine
Client (1) ←→ (N) Pret
Agent (1) ←→ (N) Pret
Client (1) ←→ (N) Transaction
Tontine (1) ←→ (N) Transaction
Client (1) ←→ (N) DemandeAdhesion
Tontine (1) ←→ (N) DemandeAdhesion
```

---

## API REST - Endpoints

### Base URL

```
http://localhost:8080/api
```

### Authentication

#### POST /register

Inscription d'un nouvel utilisateur

```json
Body: {
  "login": "string",
  "email": "string",
  "password": "string",
  "firstName": "string",
  "lastName": "string"
}
Response: 201 Created
```

#### POST /authenticate

Connexion et obtention du token JWT

```json
Body: {
  "username": "string",
  "password": "string",
  "rememberMe": boolean
}
Response: {
  "id_token": "jwt_token_string"
}
```

#### GET /account

Obtenir les informations de l'utilisateur connecté

```
Headers: Authorization: Bearer {token}
Response: AdminUserDTO
```

#### POST /account

Mettre à jour les informations de l'utilisateur

```json
Headers: Authorization: Bearer {token}
Body: AdminUserDTO
Response: 200 OK
```

---

### Gestion des Clients

#### POST /api/clients

Créer un nouveau client

```json
Headers: Authorization: Bearer {token}
Body: {
  "nom": "string",
  "prenoms": "string",
  "telephone": "string",
  "email": "string",
  "adresse": "string",
  "solde": 0,
  "actif": true,
  "agent": { "id": number }
}
Response: 201 Created + ClientDTO
```

#### GET /api/clients

Lister tous les clients (avec pagination)

```
Headers: Authorization: Bearer {token}
Query params: page, size, sort
Response: Page<ClientDTO>
```

#### GET /api/clients/{id}

Obtenir un client par ID

```
Headers: Authorization: Bearer {token}
Response: ClientDTO
```

#### PUT /api/clients/{id}

Mettre à jour un client

```json
Headers: Authorization: Bearer {token}
Body: ClientDTO
Response: 200 OK + ClientDTO
```

#### DELETE /api/clients/{id}

Supprimer un client

```
Headers: Authorization: Bearer {token}
Response: 204 No Content
```

#### GET /api/clients/\_search?query={query}

Rechercher des clients

```
Headers: Authorization: Bearer {token}
Response: Page<ClientDTO>
```

---

### Gestion des Agents

#### POST /api/agents

Créer un nouvel agent

```json
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Body: {
  "nom": "string",
  "prenoms": "string",
  "telephone": "string",
  "email": "string",
  "dateNaissance": "date",
  "lieuNaissance": "string",
  "agence": { "id": number }
}
Response: 201 Created + AgentDTO
```

#### GET /api/agents

Lister tous les agents

```
Headers: Authorization: Bearer {token}
Response: Page<AgentDTO>
```

#### GET /api/agents/{id}

Obtenir un agent par ID

```
Response: AgentDTO
```

---

### Gestion des Agences

#### POST /api/agences

Créer une nouvelle agence

```json
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Body: {
  "nom": "string",
  "codeAgence": "string",
  "localisation": "string",
  "ville": "string",
  "contact": "string",
  "gerant": { "id": number }
}
Response: 201 Created + AgenceDTO
```

#### GET /api/agences

Lister toutes les agences

```
Response: Page<AgenceDTO>
```

---

### Gestion des Tontines

#### POST /api/tontines

Créer une nouvelle tontine

```json
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Body: {
  "nom": "string",
  "description": "string",
  "montantCotisation": number,
  "frequence": "MENSUELLE",
  "dateDebut": "date",
  "dateFin": "date",
  "nombreMaxParticipants": number,
  "statut": "OUVERTE",
  "agence": { "id": number }
}
Response: 201 Created + TontineDTO
```

#### GET /api/tontines

Lister toutes les tontines

```
Response: Page<TontineDTO>
```

#### GET /api/tontines/{id}

Obtenir une tontine par ID

```
Response: TontineDTO avec clients
```

#### PUT /api/tontines/{id}

Mettre à jour une tontine

```json
Headers: Authorization: Bearer {token}
Body: TontineDTO
Response: 200 OK + TontineDTO
```

#### DELETE /api/tontines/{id}

Supprimer une tontine

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 204 No Content
```

#### POST /api/tontines/{id}/demander-suppression?motif={motif}

Agent demande la suppression d'une tontine

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Query: motif (string)
Response: 200 OK + TontineDTO
```

#### GET /api/tontines/demandes-suppression-en-attente

Lister les tontines avec demande de suppression en attente

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<TontineDTO>
```

#### POST /api/tontines/{id}/approuver-suppression

Gérant approuve la suppression (supprime la tontine)

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 200 OK
```

#### POST /api/tontines/{id}/refuser-suppression?motifRefus={motif}

Gérant refuse la suppression

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Query: motifRefus (string)
Response: 200 OK + TontineDTO
```

#### GET /api/tontines/historique-suppression

Historique de toutes les demandes de suppression

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<TontineDTO>
```

---

### Gestion des Demandes d'Adhésion

#### POST /api/demande-adhesions

Créer une demande d'adhésion

```json
Headers: Authorization: Bearer {token}
Body: {
  "client": { "id": number },
  "tontine": { "id": number },
  "justificatif": "string (optional)"
}
Response: 201 Created + DemandeAdhesionDTO
```

#### GET /api/demande-adhesions

Lister toutes les demandes

```
Response: Page<DemandeAdhesionDTO>
```

#### GET /api/demande-adhesions/{id}

Obtenir une demande par ID

```
Response: DemandeAdhesionDTO
```

#### DELETE /api/demande-adhesions/{id}

Supprimer une demande d'adhésion

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 204 No Content
```

#### POST /api/demande-adhesions/{id}/demander-suppression?motif={motif}

Agent demande la suppression d'une demande

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: 200 OK
```

#### GET /api/demande-adhesions/demandes-suppression-en-attente

Lister les demandes avec suppression en attente

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<DemandeAdhesionDTO>
```

#### POST /api/demande-adhesions/{id}/approuver-suppression

Approuver la suppression

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 200 OK
```

#### POST /api/demande-adhesions/{id}/refuser-suppression?motifRefus={motif}

Refuser la suppression

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 200 OK
```

#### GET /api/demande-adhesions/historique-suppression

Historique des demandes de suppression

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<DemandeAdhesionDTO>
```

---

### Gestion des Prêts

#### POST /api/prets

Créer un nouveau prêt (Agent)

```json
Headers: Authorization: Bearer {token}
Body: {
  "montant": number,
  "duree": number,
  "tauxInteret": number,
  "dateDebut": "date",
  "garantNom": "string",
  "garantContact": "string",
  "pieceIdentite": "base64",
  "justificatifRevenu": "base64",
  "client": { "id": number },
  "agent": { "id": number }
}
Response: 201 Created + PretDTO
```

#### POST /api/client/pret

Client demande un prêt

```json
Headers: Authorization: Bearer {token}
Security: ROLE_CLIENT
Body: PretDTO
Response: 201 Created + PretDTO
```

#### GET /api/prets

Lister tous les prêts

```
Response: Page<PretDTO>
```

#### GET /api/prets/{id}

Obtenir un prêt par ID

```
Response: PretDTO
```

#### PUT /api/prets/{id}

Mettre à jour un prêt

```json
Headers: Authorization: Bearer {token}
Body: PretDTO
Response: 200 OK
```

---

### Gestion des Transactions

#### POST /api/transactions

Créer une transaction

```json
Headers: Authorization: Bearer {token}
Body: {
  "type": "DEPOT|RETRAIT|COTISATION|PAIEMENT_PRET",
  "montant": number,
  "description": "string",
  "client": { "id": number },
  "tontine": { "id": number } // optional
}
Response: 201 Created + TransactionDTO
```

#### GET /api/transactions

Lister les transactions

```
Query params: clientId, tontineId, type, dateDebut, dateFin
Response: Page<TransactionDTO>
```

---

### Dashboard Agent

#### GET /api/agent/dashboard/{agentId}

Dashboard complet de l'agent

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: {
  "agent": AgentDTO,
  "statistiques": {...},
  "demandesPret": List<PretDTO>,
  "demandesAdhesion": List<DemandeAdhesionDTO>,
  "tontines": List<TontineDTO>,
  "clients": List<ClientDTO>
}
```

#### GET /api/agent/demandes-pret/{agentId}

Demandes de prêt en attente

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: List<PretDTO>
```

#### PUT /api/agent/demandes-pret/{pretId}/traiter?agentId={id}&accepte={bool}&justification={text}

Traiter une demande de prêt

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: 200 OK + PretDTO
```

#### GET /api/agent/demandes-adhesion/{agentId}

Demandes d'adhésion en attente

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: List<DemandeAdhesionDTO>
```

#### PUT /api/agent/demandes-adhesion/{demandeId}/approuver?agentId={id}

Approuver une demande d'adhésion

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: 200 OK + DemandeAdhesionDTO
```

#### PUT /api/agent/demandes-adhesion/{demandeId}/rejeter?agentId={id}&justificatif={text}

Rejeter une demande d'adhésion

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: 200 OK + DemandeAdhesionDTO
```

#### POST /api/agent/clients?agentId={id}

Agent crée un nouveau client

```json
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Body: ClientDTO
Response: 201 Created + ClientDTO
```

#### GET /api/agent/tontines?agentId={id}

Tontines de l'agence de l'agent

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: List<TontineDTO>
```

#### GET /api/agent/tontines/{tontineId}/details

Détails d'une tontine avec participants

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT
Response: TontineDTO avec clients
```

---

### Dashboard Client

#### GET /api/client/dashboard

Dashboard du client connecté

```
Headers: Authorization: Bearer {token}
Security: ROLE_CLIENT
Response: {
  "client": ClientDTO,
  "tontines": List<TontineDTO>,
  "prets": List<PretDTO>,
  "transactions": List<TransactionDTO>,
  "solde": number
}
```

#### POST /api/client/{clientId}/tontines/{tontineId}/demande-adhesion

Client demande adhésion à une tontine

```
Headers: Authorization: Bearer {token}
Security: ROLE_CLIENT
Response: 201 Created + DemandeAdhesionDTO
```

---

### Dashboard Gérant

#### GET /api/gerant/tontines/vue-ensemble

Vue d'ensemble de toutes les tontines

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<TontineDTO>
```

#### GET /api/gerant/tontines

Toutes les tontines

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<TontineDTO>
```

#### GET /api/gerant/agents

Tous les agents

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<AgentDTO>
```

#### GET /api/gerant/clients

Tous les clients

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<ClientDTO>
```

#### GET /api/gerant/agences

Toutes les agences

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<AgenceDTO>
```

#### GET /api/gerant/demandes-modification

Demandes de modification de tontine en attente

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<DemandeModificationDTO>
```

#### PUT /api/gerant/demandes-modification/{demandeId}/traiter?gerantId={id}&approuve={bool}

Traiter une demande de modification

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 200 OK
```

#### GET /api/gerant/demandes-desactivation

Demandes de désactivation de client en attente

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<DemandeDesactivationDTO>
```

#### PUT /api/gerant/demandes-desactivation/{demandeId}/traiter?gerantId={id}&approuve={bool}

Traiter une demande de désactivation

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 200 OK
```

#### POST /api/gerant/agences?gerantId={id}

Créer une nouvelle agence

```json
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Body: AgenceDTO
Response: 201 Created
```

#### POST /api/gerant/agents/{agentId}/affecter/{agenceId}?gerantId={id}

Affecter un agent à une agence

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 200 OK
```

#### GET /api/gerant/agences/{agenceId}/historique

Historique d'une agence

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: HistoriqueAgenceDTO
```

---

### Rapports

#### POST /api/rapports/agent/{agentId}?dateDebut={date}&dateFin={date}

Générer un rapport d'activité agent

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT ou ROLE_GERANT
Response: 201 Created + RapportDTO
```

#### POST /api/rapports/gerant/{gerantId}?dateDebut={date}&dateFin={date}

Générer un rapport d'activité gérant

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 201 Created + RapportDTO
```

#### POST /api/rapports/financier?dateDebut={date}&dateFin={date}

Générer un rapport financier global

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: 201 Created + RapportDTO
```

#### GET /api/rapports/agent/{agentId}

Récupérer les rapports d'un agent

```
Headers: Authorization: Bearer {token}
Security: ROLE_AGENT ou ROLE_GERANT
Response: List<RapportDTO>
```

#### GET /api/rapports/gerant/{gerantId}

Récupérer les rapports d'un gérant

```
Headers: Authorization: Bearer {token}
Security: ROLE_GERANT
Response: List<RapportDTO>
```

---

## Sécurité et rôles

### Rôles utilisateur

| Rôle            | Description            | Permissions                                            |
| --------------- | ---------------------- | ------------------------------------------------------ |
| **ROLE_ADMIN**  | Administrateur système | Accès complet, gestion des utilisateurs                |
| **ROLE_GERANT** | Gérant d'agences       | Gestion agences, agents, validation demandes, rapports |
| **ROLE_AGENT**  | Agent commercial       | Gestion clients, tontines, prêts, traitement demandes  |
| **ROLE_CLIENT** | Client final           | Consultation compte, demandes adhésion, demandes prêt  |

### Authentification JWT

1. **Login:** Client envoie credentials → Serveur retourne JWT token
2. **Requêtes:** Client inclut token dans header `Authorization: Bearer {token}`
3. **Validation:** Serveur valide token et extrait les informations utilisateur
4. **Expiration:** Token expire après un délai configurable

### Endpoints publics (sans authentification)

- POST /api/register
- POST /api/authenticate
- POST /api/account/reset-password/init
- POST /api/account/reset-password/finish
- GET /api/activate

### Contrôle d'accès

Les endpoints sont protégés par:

- `@PreAuthorize("hasAuthority('ROLE_XXX')")` au niveau des méthodes
- SecurityConfiguration pour la configuration globale
- JWT Filter pour valider les tokens

---

## Workflows métier

### 1. Workflow de création de client

```
Agent connecté
    ↓
Remplit formulaire client
    ↓
POST /api/agent/clients?agentId={id}
    ↓
Système génère numéro de compte unique
    ↓
Création compte User associé
    ↓
Client créé avec statut ACTIF
```

### 2. Workflow d'adhésion à une tontine

```
Client consulte tontines disponibles
    ↓
Client demande adhésion
    ↓
POST /api/client/{clientId}/tontines/{tontineId}/demande-adhesion
    ↓
DemandeAdhesion créée avec statut EN_ATTENTE
    ↓
Agent voit la demande dans son dashboard
    ↓
Agent approuve ou rejette
    ↓
PUT /api/agent/demandes-adhesion/{id}/approuver
    ↓
Si approuvé: Client ajouté à la tontine
Si rejeté: Demande archivée avec justification
```

### 3. Workflow de demande de prêt

```
Client remplit formulaire prêt
    ↓
Upload documents (pièce identité, justificatifs)
    ↓
POST /api/client/pret
    ↓
Prêt créé avec statut EN_ATTENTE
    ↓
Agent reçoit notification
    ↓
Agent examine dossier
    ↓
PUT /api/agent/demandes-pret/{id}/traiter
    ↓
Si accepté: Statut → APPROUVE
Si rejeté: Statut → REJETE + justification
    ↓
Client notifié du résultat
```

### 4. Workflow de suppression de tontine

```
Agent identifie tontine à supprimer
    ↓
POST /api/tontines/{id}/demander-suppression?motif={motif}
    ↓
Tontine: demandeSuppressionEnvoyee = true
    ↓
Gérant voit demande dans /demandes-suppression
    ↓
Gérant approuve ou refuse
    ↓
Si approuvé:
  POST /api/tontines/{id}/approuver-suppression
  → Tontine supprimée de la BD
    ↓
Si refusé:
  POST /api/tontines/{id}/refuser-suppression?motifRefus={motif}
  → demandeSuppressionEnvoyee = false
  → motifRefusSuppression enregistré
```

### 5. Workflow de création d'agence

```
Gérant connecté
    ↓
POST /api/gerant/agences?gerantId={id}
    ↓
Agence créée avec code unique
    ↓
Gérant peut affecter des agents
    ↓
POST /api/gerant/agents/{agentId}/affecter/{agenceId}
    ↓
Agent lié à l'agence
```

### 6. Workflow de transaction

```
Transaction initiée (dépôt/retrait/cotisation)
    ↓
POST /api/transactions
    ↓
Validation montant et solde
    ↓
Mise à jour solde client
    ↓
Création enregistrement transaction
    ↓
Si cotisation tontine:
  - Enregistrement dans tontine
  - Mise à jour stats tontine
```

---

## Configuration et déploiement

### Variables d'environnement

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/miabefinance
spring.datasource.username=postgres
spring.datasource.password=password

# JWT
jhipster.security.authentication.jwt.secret=your-secret-key
jhipster.security.authentication.jwt.token-validity-in-seconds=86400

# Server
server.port=8080

# Elasticsearch
spring.elasticsearch.uris=http://localhost:9200
```

### Lancement de l'application

**Backend:**

```bash
./mvnw spring-boot:run
```

**Frontend (développement):**

```bash
npm run serve
```

**Build production:**

```bash
./mvnw package -Pprod
```

L'application sera accessible sur:

- Backend: http://localhost:8080
- Frontend: http://localhost:9000 (dev) ou intégré dans le backend (prod)

---

## Notes importantes

### Workflow de suppression simplifié

Les demandes de suppression sont maintenant intégrées directement dans les entités `Tontine` et `DemandeAdhesion` via des champs booléens et de métadonnées, plutôt que via une entité séparée `DemandeSuppression`.

### Stockage de documents

Les documents (pièces d'identité, justificatifs) sont stockés en Base64 dans la base de données. Pour une application en production, il est recommandé d'utiliser un stockage externe (S3, Azure Blob, etc.).

### Pagination

Tous les endpoints de liste supportent la pagination via les paramètres:

- `page`: numéro de page (0-indexed)
- `size`: taille de page
- `sort`: tri (ex: `sort=nom,asc`)

### Recherche

Les endpoints `/_search` utilisent Elasticsearch pour des recherches full-text performantes.

---

**Version:** 1.0
**Date:** Novembre 2025
**Auteur:** Équipe MIABEFINANCE
