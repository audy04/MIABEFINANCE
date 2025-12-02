# Guide de Déploiement - MiabeFinance

## Déploiement sur Render (Gratuit)

### Prérequis

- Compte GitHub
- Code poussé sur GitHub
- Compte Render (gratuit)

### Étape 1 : Préparer votre code

1. **Assurez-vous que tous les changements sont commités** :

```bash
git add .
git commit -m "Préparation pour le déploiement"
```

2. **Poussez sur GitHub** :

```bash
git push origin master
```

### Étape 2 : Créer un compte Render

1. Allez sur [https://render.com](https://render.com)
2. Cliquez sur "Get Started" ou "Sign Up"
3. Connectez-vous avec votre compte GitHub
4. Autorisez Render à accéder à vos repositories

### Étape 3 : Créer la base de données PostgreSQL

1. Dans le dashboard Render, cliquez sur "New +" → "PostgreSQL"
2. Configurez :
   - **Name** : `miabefinance-db`
   - **Database** : `miabefinance`
   - **User** : `miabefinance`
   - **Region** : Choisissez le plus proche (ex: Frankfurt pour l'Europe)
   - **Plan** : Free
3. Cliquez sur "Create Database"
4. Attendez que la base soit provisionnée (2-3 minutes)

### Étape 4 : Déployer l'application

#### Option A : Avec render.yaml (Recommandé)

1. Cliquez sur "New +" → "Blueprint"
2. Sélectionnez votre repository GitHub `MIABEFINANCE`
3. Render détectera automatiquement le fichier `render.yaml`
4. Cliquez sur "Apply"

#### Option B : Manuellement

1. Cliquez sur "New +" → "Web Service"
2. Sélectionnez votre repository GitHub
3. Configurez :
   - **Name** : `miabefinance`
   - **Region** : Même région que la base de données
   - **Branch** : `master`
   - **Runtime** : Java
   - **Build Command** : `./mvnw clean package -Pprod -DskipTests`
   - **Start Command** : `java -jar target/*.jar --spring.profiles.active=prod`
   - **Plan** : Free

### Étape 5 : Configurer les variables d'environnement

Dans la section "Environment" de votre service web :

```
SPRING_DATASOURCE_URL=<URL de votre base PostgreSQL>
SPRING_DATASOURCE_USERNAME=miabefinance
SPRING_DATASOURCE_PASSWORD=<mot de passe de la base>
SPRING_PROFILES_ACTIVE=prod
JAVA_TOOL_OPTIONS=-Xmx512m
FEDAPAY_API_KEY=<votre clé API FedaPay>
FEDAPAY_ENVIRONMENT=sandbox
```

**Pour obtenir l'URL de la base de données** :

1. Allez dans votre base de données PostgreSQL sur Render
2. Copiez l'URL "Internal Database URL"

### Étape 6 : Désactiver Elasticsearch temporairement

Elasticsearch n'est pas disponible gratuitement sur Render. Pour désactiver :

Ajoutez cette variable d'environnement :

```
SPRING_AUTOCONFIGURE_EXCLUDE=org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchDataAutoConfiguration,org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchRestClientAutoConfiguration
```

### Étape 7 : Déployer

1. Cliquez sur "Create Web Service"
2. Render va automatiquement :
   - Cloner votre code
   - Installer les dépendances
   - Builder l'application
   - Démarrer le serveur
3. Le premier déploiement prend 10-15 minutes

### Étape 8 : Vérifier le déploiement

1. Une fois le déploiement terminé, vous verrez "Live" en vert
2. Cliquez sur l'URL fournie (ex: `https://miabefinance.onrender.com`)
3. Vous devriez voir votre application !

### Étape 9 : Créer un compte admin

Connectez-vous via SSH ou utilisez les logs pour créer un compte :

```bash
# L'application JHipster crée automatiquement un compte admin
# Username: admin
# Password: admin (à changer immédiatement !)
```

## Limitations du Plan Gratuit

- **Service Web** :

  - 750 heures/mois
  - Le service s'endort après 15 min d'inactivité
  - Premier accès après sommeil : 30-60 secondes
  - 512 MB RAM

- **Base de données** :
  - 1 GB de stockage
  - Expire après 90 jours (nécessite upgrade)
  - Pas de backups automatiques

## Mise à jour de l'application

```bash
# 1. Faire vos modifications localement
git add .
git commit -m "Nouvelle fonctionnalité"
git push origin master

# 2. Render redéploie automatiquement !
```

## Upgrade vers un plan payant

- **Web Service** : $7/mois (toujours actif, plus de RAM)
- **PostgreSQL** : $7/mois (backups, pas d'expiration)

## Alternatives

### Heroku

- Plus cher ($5-7/mois)
- Plus stable
- Meilleur support

### Railway

- $5/mois
- Inclut PostgreSQL
- Interface moderne

### DigitalOcean App Platform

- $5/mois
- Inclut $200 de crédit gratuit (60 jours)

## Dépannage

### Erreur de mémoire

Ajoutez : `JAVA_TOOL_OPTIONS=-Xmx512m`

### Timeout au build

Augmentez le temps : `render.yaml` → `buildCommand` → ajoutez `-DskipTests`

### Base de données ne se connecte pas

Vérifiez que l'URL commence par `jdbc:postgresql://` et non `postgres://`

Si elle commence par `postgres://`, ajoutez cette variable :

```
SPRING_DATASOURCE_URL=jdbc:postgresql://<le reste de l'URL>
```

## Support

- Documentation Render : https://render.com/docs
- Forum JHipster : https://stackoverflow.com/questions/tagged/jhipster
