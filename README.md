# MiabeFinance

Application de gestion de microfinance pensée pour le contexte africain : comptes clients, tontines, demandes de prêt, paiements mobiles (FedaPay), rapports d'activité. La sécurité des données financières est au cœur du projet : contrôle d'accès par rôle, traçabilité des opérations, validation des suppressions par un gérant.

Démo : https://miabefinance.onrender.com

## Rôles

| Rôle | Ce qu'il peut faire |
| --- | --- |
| Client | consulter son solde, rejoindre une tontine, demander un prêt, payer ses cotisations (Flooz, T-Money via FedaPay) |
| Agent | gérer ses clients, traiter les demandes d'adhésion et de prêt, demander la suppression d'une tontine |
| Gérant | piloter les agences et les agents, valider ou refuser les demandes (suppression, modification, désactivation), générer les rapports |
| Administrateur | gérer les comptes utilisateurs |

## Structure

```
backend/    API REST Spring Boot 3 (Java 17), PostgreSQL, migrations Flyway
frontend/   Interface Vue 3 + Vite, Bootstrap 4
Dockerfile  construit le frontend puis le backend qui le sert (une seule image)
render.yaml déploiement sur Render (service web + base PostgreSQL)
```

Le backend suit une organisation classique en couches :

```
config/      sécurité (JWT), CORS, configuration de l'application
domain/      entités JPA
repository/  accès aux données (Spring Data JPA)
service/     règles métier, DTO et conversions (MapStruct)
web/rest/    contrôleurs REST
```

## Lancer en local

Prérequis : Java 17, Node.js 22, une base PostgreSQL.

1. Copier `.env.example` en `.env`, remplir les valeurs, puis les charger dans le terminal.
2. Backend (port 8080) :

   ```
   cd backend
   ./mvnw spring-boot:run
   ```

   Au premier démarrage, Flyway crée le schéma et un compte `admin` / `admin` : changer ce mot de passe tout de suite.

3. Frontend (port 9000, les appels `/api` sont transmis au backend) :

   ```
   cd frontend
   npm install
   npm run dev
   ```

## Tests

```
cd backend
./mvnw test
```

Les tests démarrent l'application complète sur une base H2 en mode PostgreSQL construite par les migrations Flyway, vérifient que chaque entité correspond au schéma, puis testent l'authentification, la pagination, le cloisonnement des données entre clients et les tableaux de bord de chaque rôle.

## Base de données

Le schéma est versionné dans `backend/src/main/resources/db/migration` :

- `V1__schema_initial.sql` : schéma complet (repris de l'ancienne version) ;
- `V2__aligner_demande_suppression.sql` : colonnes manquantes de la table `demande_suppression`.

Sur une base existante, Flyway enregistre l'état actuel comme version 1 (`baseline-on-migrate`) puis applique seulement les migrations suivantes : les données ne sont pas touchées.

## Configuration

Aucun secret n'est écrit dans le code : tout passe par des variables d'environnement (voir `.env.example`). En production sur Render, les clés FedaPay et les identifiants SMTP se saisissent dans le tableau de bord du service.
