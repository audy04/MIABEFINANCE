# Problèmes rencontrés et solutions

Ce document liste les problèmes identifiés lors de la création d'entités et leurs solutions.

## 📋 Problèmes résolus

### 1. ✅ Création automatique d'utilisateur pour les agents

**Problème :**

- Lors de la création d'un agent, l'utilisateur associé n'était pas créé automatiquement
- Le gérant devait manuellement :
  1. Créer l'agent
  2. Aller dans la gestion des utilisateurs
  3. Créer un utilisateur
  4. Assigner le rôle ROLE_AGENT
  5. Associer l'utilisateur à l'agent

**Solution implémentée :**

- Création automatique dans `AgentServiceImpl.save()` (commit: eaf0bb0)
- L'utilisateur est créé automatiquement avec :
  - Login basé sur l'email ou le nom
  - Mot de passe par défaut : `agent123`
  - Rôle : `ROLE_AGENT`
  - Nom et email synchronisés avec l'agent

**Instructions pour l'utilisateur :**

1. Créez simplement un agent via le formulaire
2. Le compte utilisateur est créé automatiquement
3. L'agent peut se connecter avec son email/login et le mot de passe `agent123`
4. **Important :** Demandez à l'agent de changer son mot de passe lors de la première connexion

---

### 2. ✅ Erreur d'authentification FedaPay (401 Unauthorized)

**Problème :**

- Lors de l'initialisation d'une transaction de paiement, l'API FedaPay retournait une erreur 401
- Message d'erreur : `"Erreur d'authentification."`
- Les transactions de paiement ne pouvaient pas être créées

**Cause racine :**

- Les clés API FedaPay n'étaient pas configurées correctement
- L'application utilisait des valeurs de placeholder (`pk_sandbox_YOUR_PUBLIC_KEY` et `sk_sandbox_YOUR_PRIVATE_KEY`)
- En production sur Render, aucune variable d'environnement n'était définie pour les clés API

**Solution implémentée :**

- Ajout de la configuration FedaPay dans `application-prod.yml` avec support des variables d'environnement
- Les clés peuvent maintenant être configurées via des variables d'environnement sur Render :
  - `FEDAPAY_PUBLIC_KEY` : Clé publique FedaPay
  - `FEDAPAY_PRIVATE_KEY` : Clé privée FedaPay
  - `FEDAPAY_ENVIRONMENT` : Environnement (sandbox ou live)
  - `FEDAPAY_CALLBACK_URL` : URL de webhook
  - `FEDAPAY_RETURN_URL` : URL de retour après paiement

**Instructions pour l'utilisateur :**

1. Créez un compte FedaPay sandbox sur https://sandbox.fedapay.com/
2. Obtenez vos clés API depuis le dashboard FedaPay
3. Configurez les variables d'environnement sur Render (voir `CONFIGURATION-FEDAPAY.md`)
4. Redémarrez l'application sur Render
5. Testez un paiement avec les numéros de test FedaPay

**Documentation détaillée :**
Consultez le fichier `CONFIGURATION-FEDAPAY.md` pour le guide complet de configuration.

---

## ⚠️ Problèmes identifiés nécessitant une action

### 3. Calendrier (Datepicker) ne s'affiche pas lors de la création d'agent

**Problème :**
Le composant `<b-form-datepicker>` de Bootstrap-Vue ne s'affiche pas correctement.

**Cause racine :**

- L'application utilise **Vue 3.5.13**
- Bootstrap-Vue 2.23.1 est compatible uniquement avec **Vue 2**
- Incompatibilité entre les versions

**Solutions possibles :**

#### Option A : Utiliser l'input HTML5 natif (Recommandé - Simple) ⭐

**Avantages :**

- Aucune dépendance supplémentaire
- Fonctionne sur tous les navigateurs modernes
- Style cohérent avec le reste du formulaire

**Implémentation :**
Le formulaire utilise déjà un fallback avec `<input type="date">` (ligne 207-214 de agent-update.vue).
Le datepicker Bootstrap-Vue peut être complètement supprimé.

#### Option B : Installer un date picker compatible Vue 3

**Package recommandé :** `@vuepic/vue-datepicker`

```bash
npm install @vuepic/vue-datepicker
```

**Avantages :**

- Compatible Vue 3
- Riche en fonctionnalités
- Personnalisable

**Inconvénients :**

- Dépendance supplémentaire
- Nécessite configuration et style

### 4. Liste des gérants vide lors de la création d'agence

**Problème :**
Lors de la création d'une agence, aucun gérant n'apparaît dans la liste déroulante.

**Cause racine :**
Il n'existe probablement aucun gérant dans la base de données.

**Vérification :**

```sql
SELECT * FROM jhi_user u
JOIN jhi_user_authority ua ON u.id = ua.user_id
WHERE ua.authority_name = 'ROLE_GERANT';
```

**Solutions :**

#### Option A : Créer un gérant via l'interface admin

1. Connectez-vous en tant qu'admin
2. Allez dans **Administration > Gestion des utilisateurs**
3. Créez un nouvel utilisateur avec :
   - Login : `gerant`
   - Email : `gerant@miabefinance.com`
   - Rôle : `ROLE_GERANT`
4. Allez dans **Entités > Gérant**
5. Créez une nouvelle entrée gérant associée à cet utilisateur

#### Option B : Migration Liquibase pour données de test

Créez un fichier de migration pour ajouter un gérant de test en environnement dev :

```xml
<!-- 20251205100000_add_default_gerant.xml -->
<changeSet id="20251205100000-1" author="system" context="dev,faker">
    <insert tableName="jhi_user">
        <column name="id" valueNumeric="1050"/>
        <column name="login" value="gerant"/>
        <column name="password_hash" value="$2a$10$gSAhZrxMllrbgj/kkK9UceBPpChGWJA7SYIb1Mqo.n5aNLq1/oRrC"/>
        <column name="first_name" value="Gérant"/>
        <column name="last_name" value="Principal"/>
        <column name="email" value="gerant@miabefinance.com"/>
        <column name="activated" valueBoolean="true"/>
        <column name="lang_key" value="fr"/>
        <column name="created_by" value="system"/>
        <column name="created_date" valueDate="now()"/>
    </insert>

    <insert tableName="jhi_user_authority">
        <column name="user_id" valueNumeric="1050"/>
        <column name="authority_name" value="ROLE_GERANT"/>
    </insert>

    <insert tableName="gerant">
        <column name="id" valueNumeric="1050"/>
        <column name="nom" value="Principal"/>
        <column name="prenoms" value="Gérant"/>
        <column name="telephone" value="+229 XX XX XX XX"/>
        <column name="email" value="gerant@miabefinance.com"/>
        <column name="user_id" valueNumeric="1050"/>
    </insert>
</changeSet>
```

---

## 🎯 Actions recommandées (par ordre de priorité)

### Priorité 1 : Créer un gérant (Urgent)

Sans gérant, impossible de :

- Créer des agences
- Gérer l'organisation

**Action immédiate :**

1. Connectez-vous en tant qu'admin
2. Suivez l'Option A ci-dessus pour créer un gérant manuellement

### Priorité 2 : Valider le datepicker

**Action :**

1. Testez le champ date de naissance lors de la création d'agent
2. Si le fallback HTML5 `<input type="date">` fonctionne correctement, le problème est résolu
3. Sinon, envisagez l'Option B (installer @vuepic/vue-datepicker)

### Priorité 3 : Documentation utilisateur

Créez un guide pour les administrateurs expliquant :

- Comment créer le premier gérant
- Les mots de passe par défaut (agent123)
- Le processus de création agent → compte automatique

---

## 📝 Notes techniques

### Changements de code effectués

**Création automatique d'utilisateur pour agents (commit eaf0bb0) :**

1. `src/main/java/com/memoire/miabefinance/service/impl/AgentServiceImpl.java`

   - Ajout création automatique d'utilisateur
   - Injection PasswordEncoder et AuthorityRepository
   - Génération login unique
   - Assignment automatique ROLE_AGENT

2. `src/main/webapp/app/entities/agent/agent-update.vue`

   - Suppression du champ de sélection utilisateur
   - Ajout message informatif sur création auto
   - Style pour le message d'information

3. `src/main/webapp/app/entities/agent/agent-update.component.ts`
   - Champ `user` rendu optionnel dans validation

**Configuration FedaPay (commit actuel) :**

1. `src/main/resources/config/application-prod.yml`

   - Ajout configuration FedaPay avec variables d'environnement
   - Support des clés API via FEDAPAY_PUBLIC_KEY et FEDAPAY_PRIVATE_KEY
   - Configuration des URLs de callback et retour

2. `CONFIGURATION-FEDAPAY.md`
   - Guide complet pour obtenir les clés API FedaPay
   - Instructions de configuration sur Render
   - Procédures de test et dépannage
   - Guide de passage en production

### Compatibilité

**Vue 3 vs Bootstrap-Vue :**

- Bootstrap-Vue 2.x : Compatible Vue 2 uniquement
- Bootstrap-Vue 3 : N'existe pas (projet archivé)
- Alternative : BootstrapVue-Next (beta, non stable)

**Recommandation :**
Pour un projet Vue 3, utiliser des composants UI modernes comme :

- PrimeVue
- Element Plus
- Naive UI
- Ou composants HTML5 natifs

---

## 🔄 Prochaines étapes suggérées

1. [ ] **URGENT** : Configurer les clés API FedaPay sur Render (voir CONFIGURATION-FEDAPAY.md)
2. [ ] Créer un gérant par défaut en production
3. [ ] Tester la création d'agent et vérifier le compte auto-créé
4. [ ] Tester un paiement FedaPay avec les numéros de test
5. [ ] Décider de la stratégie date picker (natif ou lib tierce)
6. [ ] Créer une documentation utilisateur
7. [ ] Ajouter une fonctionnalité "changer mot de passe" pour les agents

---

## 💡 Pour aller plus loin

### Amélioration future : Système d'invitation

Au lieu d'un mot de passe par défaut, implémenter :

1. Génération d'un token d'activation
2. Envoi d'email à l'agent avec le lien
3. L'agent choisit son mot de passe lors de la première connexion
4. Token expire après 24h

### Amélioration future : Auto-création pour autres rôles

Appliquer le même pattern pour :

- **Client** : Créer user avec ROLE_CLIENT automatiquement
- **Gérant** : Créer user avec ROLE_GERANT automatiquement

Cela simplifierait grandement la gestion des utilisateurs.
