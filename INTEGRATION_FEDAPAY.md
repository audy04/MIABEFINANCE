# Guide d'Intégration FedaPay - MIABEFINANCE

## Vue d'ensemble

Ce document décrit l'intégration complète de FedaPay dans l'application MIABEFINANCE pour permettre aux clients d'effectuer des dépôts mensuels via Mobile Money (T-Money, Flooz).

## Fichiers créés

### Backend (Java/Spring Boot)

#### 1. Entité et Base de données

- `src/main/java/com/memoire/miabefinance/domain/Paiement.java` - Entité JPA
- `src/main/resources/config/liquibase/changelog/20251126132326_added_entity_Paiement.xml` - Changelog Liquibase
- `src/main/resources/config/liquibase/changelog/20251126132326_added_entity_constraints_Paiement.xml` - Contraintes

#### 2. Repository

- `src/main/java/com/memoire/miabefinance/repository/PaiementRepository.java`
- `src/main/java/com/memoire/miabefinance/repository/search/PaiementSearchRepository.java`

#### 3. Service & DTO

- `src/main/java/com/memoire/miabefinance/service/dto/PaiementDTO.java`
- `src/main/java/com/memoire/miabefinance/service/mapper/PaiementMapper.java`
- `src/main/java/com/memoire/miabefinance/service/PaiementService.java`
- `src/main/java/com/memoire/miabefinance/service/impl/PaiementServiceImpl.java`
- `src/main/java/com/memoire/miabefinance/service/FedaPayService.java`

#### 4. REST API

- `src/main/java/com/memoire/miabefinance/web/rest/PaiementResource.java`

#### 5. Configuration

- `src/main/java/com/memoire/miabefinance/config/FedaPayProperties.java`
- `src/main/java/com/memoire/miabefinance/config/RestTemplateConfiguration.java`
- `src/main/resources/config/application.yml` (modifié)

### Frontend (Vue.js)

- `src/main/webapp/app/entities/paiement/depot-paiement.vue` - Interface de dépôt
- `src/main/webapp/app/entities/paiement/historique-paiements.vue` - Historique des paiements

## Configuration requise

### 1. Créer un compte FedaPay

1. Rendez-vous sur https://fedapay.com
2. Créez un compte marchand
3. Récupérez vos clés API (sandbox pour les tests)

### 2. Configuration de l'application

Modifiez le fichier `src/main/resources/config/application.yml` :

```yaml
application:
  fedapay:
    public-key: pk_sandbox_VOTRE_CLE_PUBLIQUE
    private-key: sk_sandbox_VOTRE_CLE_PRIVEE
    environment: sandbox # ou 'live' pour la production
    callback-url: http://localhost:8080/api/paiements/webhook
```

### 3. Démarrage de l'application

```bash
# Backend
./mvnw clean install
./mvnw spring-boot:run

# Les migrations Liquibase s'exécuteront automatiquement
```

## Intégration dans le Dashboard Client

### Option 1 : Ajout dans le menu de navigation

Dans `src/main/webapp/app/Sidebar/sidebar-client.vue`, ajoutez :

```vue
<router-link to="/paiements/depot" class="nav-item">
  <i class="bi bi-cash-coin"></i>
  <span>Effectuer un dépôt</span>
</router-link>

<router-link to="/paiements/historique" class="nav-item">
  <i class="bi bi-clock-history"></i>
  <span>Historique des paiements</span>
</router-link>
```

### Option 2 : Routes Vue Router

Dans `src/main/webapp/app/router/entities.ts`, ajoutez :

```typescript
import DepotPaiement from '@/entities/paiement/depot-paiement.vue';
import HistoriquePaiements from '@/entities/paiement/historique-paiements.vue';

// Dans le tableau de routes :
{
  path: '/paiements/depot',
  name: 'DepotPaiement',
  component: DepotPaiement,
  meta: { authorities: [Authority.USER, Authority.CLIENT] }
},
{
  path: '/paiements/historique',
  name: 'HistoriquePaiements',
  component: HistoriquePaiements,
  meta: { authorities: [Authority.USER, Authority.CLIENT] }
}
```

### Option 3 : Intégration directe dans le dashboard

Dans `src/main/webapp/app/Dashboard/client-dashboard.vue`, ajoutez une section :

```vue
<template>
  <div class="client-dashboard">
    <!-- ... contenu existant ... -->

    <!-- Section Paiements -->
    <div class="paiements-section">
      <h2>Mes Paiements</h2>

      <!-- Bouton de dépôt rapide -->
      <button @click="afficherDepot = true" class="btn btn-primary">
        <i class="bi bi-plus-circle"></i>
        Effectuer un dépôt
      </button>

      <!-- Historique récent -->
      <historique-paiements />
    </div>
  </div>
</template>

<script>
import HistoriquePaiements from '@/entities/paiement/historique-paiements.vue';
import DepotPaiement from '@/entities/paiement/depot-paiement.vue';

export default {
  components: {
    HistoriquePaiements,
    DepotPaiement,
  },
};
</script>
```

## Endpoints API disponibles

### Gestion des paiements

```
POST   /api/paiements/initier          - Initier un paiement avec FedaPay
GET    /api/paiements/verifier/:id     - Vérifier le statut d'un paiement
POST   /api/paiements/webhook           - Webhook FedaPay (notifications)
GET    /api/paiements/client/:id        - Paiements d'un client
GET    /api/paiements/tontine/:id       - Paiements d'une tontine
GET    /api/paiements                   - Tous les paiements
GET    /api/paiements/:id               - Détails d'un paiement
PUT    /api/paiements/:id               - Mettre à jour un paiement
DELETE /api/paiements/:id               - Supprimer un paiement
```

## Flux de paiement

1. **Client initie un paiement** :

   - Sélectionne une tontine
   - Entre le montant et son numéro de téléphone
   - Clique sur "Payer"

2. **Backend crée la transaction** :

   - Appelle l'API FedaPay
   - Enregistre le paiement avec statut "EN_ATTENTE"
   - Retourne les informations au client

3. **Client valide sur son téléphone** :

   - Reçoit un USSD prompt
   - Compose le code pour confirmer
   - Valide avec son PIN

4. **FedaPay traite le paiement** :

   - Envoie un webhook à l'application
   - L'application met à jour le statut

5. **Client voit la confirmation** :
   - Statut passe à "APPROUVE"
   - Solde est mis à jour (si applicable)

## Tests

### Mode Sandbox

FedaPay fournit des numéros de test pour le mode sandbox :

**T-Money (succès)** : 90000001
**T-Money (échec)** : 90000002
**Flooz (succès)** : 91000001
**Flooz (échec)** : 91000002

### Test d'intégration

```bash
# Démarrer l'application en mode dev
./mvnw spring-boot:run

# Accéder à l'interface
http://localhost:8080

# Se connecter en tant que client
# Naviguer vers "Effectuer un dépôt"
# Utiliser un numéro de test
```

## Sécurité

1. **Clés API** : Ne jamais exposer les clés privées côté client
2. **HTTPS** : Utiliser HTTPS en production
3. **Webhook** : Vérifier la signature FedaPay (à implémenter)
4. **Validation** : Valider tous les montants et données

## Webhook Configuration

Pour configurer le webhook FedaPay :

1. Connectez-vous à votre dashboard FedaPay
2. Allez dans Paramètres > Webhooks
3. Ajoutez l'URL : `https://votre-domaine.com/api/paiements/webhook`
4. Sélectionnez les événements : `transaction.approved`, `transaction.declined`

## Tarifs FedaPay

- **Mobile Money** : ~2-3% par transaction
- **Cartes bancaires** : ~3.5-4% par transaction
- **Pas de frais d'abonnement**
- **Frais uniquement sur transactions réussies**

## Support

### Documentation FedaPay

- Documentation : https://docs.fedapay.com
- API Reference : https://docs.fedapay.com/api

### Contact

- Email support FedaPay : support@fedapay.com
- Discord : https://discord.gg/fedapay

## Prochaines étapes

1. ✅ Backend complet implémenté
2. ✅ Interfaces Vue.js créées
3. ⏳ Intégrer les composants dans le dashboard client
4. ⏳ Tester avec les numéros sandbox
5. ⏳ Configurer le webhook en production
6. ⏳ Obtenir les vraies clés API FedaPay
7. ⏳ Déployer en production

## Notes importantes

- Les paiements sont liés aux clients et optionnellement aux tontines
- Le statut est mis à jour automatiquement via webhook
- L'historique est accessible par client
- Les montants sont en FCFA (XOF)
- Support de T-Money, Flooz et cartes bancaires
