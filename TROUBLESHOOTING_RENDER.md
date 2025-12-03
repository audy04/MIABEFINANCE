# 🔧 Dépannage Render - Repository non visible

## Problème : Le repository MIABEFINANCE ne s'affiche pas sur Render

### Solution 1 : Autoriser l'accès GitHub à Render

1. **Vérifier les autorisations GitHub** :

   - Allez sur [GitHub Settings](https://github.com/settings/installations)
   - Cherchez **"Render"** dans la liste des applications
   - Cliquez sur **"Configure"**

2. **Donner l'accès au repository** :

   - Dans "Repository access", sélectionnez :
     - **"All repositories"** (recommandé)
     - OU **"Only select repositories"** → Cochez **MIABEFINANCE**
   - Cliquez sur **"Save"**

3. **Retourner sur Render** :
   - Rechargez la page
   - Le repository devrait maintenant apparaître

---

### Solution 2 : Rafraîchir la liste des repositories

1. Sur Render, cliquez sur votre **profil** (en haut à droite)
2. Allez dans **"Account Settings"**
3. Section **"GitHub"**, cliquez sur **"Disconnect"**
4. Cliquez sur **"Connect GitHub"** à nouveau
5. Autorisez l'accès
6. Retournez au dashboard et vérifiez

---

### Solution 3 : Déploiement manuel (si les solutions ci-dessus ne marchent pas)

Au lieu d'utiliser Blueprint, déployez manuellement :

#### Étape 1 : Créer la base de données PostgreSQL

1. Cliquez sur **"New +"** → **"PostgreSQL"**
2. Configurez :
   - **Name** : `miabefinance-db`
   - **Database** : `miabefinance`
   - **User** : `miabefinance`
   - **Region** : Frankfurt
   - **Plan** : Free
3. Cliquez sur **"Create Database"**
4. Attendez 2-3 minutes

#### Étape 2 : Créer le service web

1. Cliquez sur **"New +"** → **"Web Service"**
2. Sélectionnez **"Build and deploy from a Git repository"**
3. Si MIABEFINANCE n'apparaît pas :
   - Cliquez sur **"Configure account"**
   - Donnez l'accès au repository (voir Solution 1)
   - Revenez et rafraîchissez
4. Sélectionnez le repository **MIABEFINANCE**

#### Étape 3 : Configurer le service

```yaml
Name: miabefinance
Region: Frankfurt
Branch: master
Runtime: Java
Build Command: ./mvnw clean package -Pprod -DskipTests
Start Command: java -Xmx512m -Dserver.port=$PORT -jar target/*.jar --spring.profiles.active=prod
Plan: Free
```

#### Étape 4 : Variables d'environnement

Dans **"Environment"**, ajoutez :

```bash
# Clé JWT (générer avec: openssl rand -base64 64)
JHIPSTER_SECURITY_AUTHENTICATION_JWT_BASE64_SECRET=VotreCleGeneree

# Base de données (copier depuis votre DB PostgreSQL)
SPRING_DATASOURCE_URL=jdbc:postgresql://dpg-xxxxx-a.frankfurt-postgres.render.com/miabefinance
SPRING_DATASOURCE_USERNAME=miabefinance
SPRING_DATASOURCE_PASSWORD=VotreMotDePasse

# Spring
SPRING_PROFILES_ACTIVE=prod

# Java
JAVA_TOOL_OPTIONS=-Xmx512m -Xms256m

# Désactiver Elasticsearch
SPRING_AUTOCONFIGURE_EXCLUDE=org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchDataAutoConfiguration,org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchRestClientAutoConfiguration

# FedaPay
FEDAPAY_PUBLIC_KEY=pk_sandbox_VOTRE_CLE
FEDAPAY_PRIVATE_KEY=sk_sandbox_VOTRE_CLE
FEDAPAY_ENVIRONMENT=sandbox
FEDAPAY_CALLBACK_URL=https://votre-app.onrender.com/api/paiements/webhook
FEDAPAY_RETURN_URL=https://votre-app.onrender.com/#/paiement-succes
```

#### Étape 5 : Démarrer le déploiement

1. Cliquez sur **"Create Web Service"**
2. Render va builder et déployer (10-15 minutes)
3. Suivez les logs pour voir la progression

---

## Comment obtenir l'URL de la base de données PostgreSQL

1. Allez dans **Dashboard** → **miabefinance-db** (votre base PostgreSQL)
2. Cherchez **"Internal Database URL"** ou **"Connection String"**
3. Elle ressemble à : `postgres://user:password@host/database`
4. **IMPORTANT** : Modifiez-la pour Spring Boot :
   - Changez `postgres://` en `jdbc:postgresql://`
   - Exemple :
     ```
     postgres://miabefinance:abc123@dpg-xxx.frankfurt-postgres.render.com/miabefinance
     devient
     jdbc:postgresql://dpg-xxx.frankfurt-postgres.render.com/miabefinance
     ```

---

## Vérifications importantes

### ✅ Checklist avant déploiement

- [ ] Repository est sur GitHub (public ou privé)
- [ ] Vous êtes connecté à GitHub sur Render
- [ ] Render a l'autorisation d'accéder au repository
- [ ] Le repository contient le fichier `render.yaml`
- [ ] Le fichier `mvnw` est exécutable (sur Linux/Mac)

### 🔍 Vérifier que mvnw est exécutable

Si vous êtes sur **Windows** et que vous avez créé le repository localement :

```bash
# Sur Git Bash ou WSL
cd D:/MEMOIRE/MIABEFINANCE
git update-index --chmod=+x mvnw
git commit -m "Rendre mvnw exécutable"
git push origin master
```

---

## Autres causes possibles

### Repository privé sans accès

Si votre repository est **privé** :

1. Assurez-vous que Render a l'autorisation d'y accéder
2. Lors de la connexion GitHub, sélectionnez **"All repositories"**
3. Ou donnez explicitement l'accès à MIABEFINANCE

### Organisation GitHub

Si le repository est dans une **organisation** :

1. L'organisation doit autoriser Render
2. Allez dans les paramètres de l'organisation GitHub
3. **Settings** → **Third-party access** → Autorisez **Render**

### Cache Render

Parfois Render garde un cache :

1. Déconnectez votre compte GitHub de Render
2. Reconnectez-vous
3. La liste sera rafraîchie

---

## Solution Alternative : URL Publique du Repository

Si rien ne fonctionne, utilisez l'URL publique :

1. Sur Render, **"New +"** → **"Web Service"**
2. Sélectionnez **"Public Git repository"**
3. Entrez l'URL : `https://github.com/VOTRE_USERNAME/MIABEFINANCE`
4. Continuez la configuration normalement

---

## Besoin d'aide supplémentaire ?

Si le problème persiste :

1. **Vérifiez le nom du repository** :

   - Est-ce exactement "MIABEFINANCE" ?
   - Ou "miabefinance" (minuscules) ?

2. **Vérifiez votre compte GitHub** :

   - Sur quel compte est le repository ?
   - Êtes-vous connecté au bon compte sur Render ?

3. **Contactez le support Render** :

   - Email : support@render.com
   - Ils sont généralement très réactifs

4. **Utilisez le déploiement manuel** (Solution 3 ci-dessus)

---

## Une fois le problème résolu

Après avoir résolu le problème d'accès :

1. ✅ Sélectionnez le repository MIABEFINANCE
2. ✅ Utilisez Blueprint (render.yaml sera détecté automatiquement)
3. ✅ Ou suivez le déploiement manuel ci-dessus
4. ✅ Configurez les variables FedaPay
5. ✅ Testez l'application

---

**Bonne chance ! 🚀**
