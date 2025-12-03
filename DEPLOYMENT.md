# Guide de Déploiement - MIABEFINANCE

Ce guide complet vous aidera à déployer votre application MIABEFINANCE en production.

## Table des Matières

1. [Déploiement sur Render (Gratuit)](#déploiement-sur-render-gratuit)
2. [Déploiement avec Docker](#déploiement-avec-docker)
3. [Déploiement sur VPS/Serveur Dédié](#déploiement-sur-vpsserveur-dédié)
4. [Configuration de Production](#configuration-de-production)

---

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

---

## Déploiement avec Docker

### Prérequis

- Docker et Docker Compose installés
- Serveur avec au minimum 2 GB RAM

### 1. Créer le fichier docker-compose.prod.yml

Créez un fichier `docker-compose.prod.yml` à la racine du projet.

### 2. Build de l'image Docker

```bash
# Build de l'application et création de l'image Docker
npm run java:docker:prod
```

### 3. Configuration des variables d'environnement

Créez un fichier `.env.prod` :

```bash
# PostgreSQL
POSTGRES_USER=miabefinance
POSTGRES_PASSWORD=VotreMotDePasseSecurise
POSTGRES_DB=miabefinance

# Application
SPRING_DATASOURCE_URL=jdbc:postgresql://postgresql:5432/miabefinance
SPRING_DATASOURCE_USERNAME=miabefinance
SPRING_DATASOURCE_PASSWORD=VotreMotDePasseSecurise
JHIPSTER_SECURITY_AUTHENTICATION_JWT_BASE64_SECRET=VotreCleSecrete

# FedaPay
FEDAPAY_PUBLIC_KEY=pk_live_VOTRE_CLE_PUBLIQUE
FEDAPAY_PRIVATE_KEY=sk_live_VOTRE_CLE_PRIVEE
FEDAPAY_ENVIRONMENT=live
FEDAPAY_CALLBACK_URL=https://votre-domaine.com/api/paiements/webhook
FEDAPAY_RETURN_URL=https://votre-domaine.com/#/paiement-succes
```

### 4. Démarrer l'application

```bash
# Démarrer tous les services
docker-compose --env-file .env.prod -f docker-compose.prod.yml up -d

# Vérifier les logs
docker-compose -f docker-compose.prod.yml logs -f miabefinance

# Vérifier le statut
docker-compose -f docker-compose.prod.yml ps
```

### 5. Arrêter l'application

```bash
docker-compose -f docker-compose.prod.yml down
```

---

## Déploiement sur VPS/Serveur Dédié

### Prérequis

- Serveur Ubuntu 20.04/22.04 ou Debian
- Accès root ou sudo
- Nom de domaine configuré (optionnel)

### 1. Préparation du Serveur

```bash
# Mettre à jour le système
sudo apt update && sudo apt upgrade -y

# Installer Java 17
sudo apt install openjdk-17-jdk -y
java -version

# Installer PostgreSQL
sudo apt install postgresql postgresql-contrib -y
sudo systemctl enable postgresql
sudo systemctl start postgresql

# Installer Nginx (reverse proxy)
sudo apt install nginx -y
sudo systemctl enable nginx
sudo systemctl start nginx
```

### 2. Configurer PostgreSQL

```bash
# Se connecter à PostgreSQL
sudo -u postgres psql

# Créer la base de données et l'utilisateur
CREATE DATABASE miabefinance;
CREATE USER miabefinance WITH ENCRYPTED PASSWORD 'VotreMotDePasseSecurise';
GRANT ALL PRIVILEGES ON DATABASE miabefinance TO miabefinance;
\q
```

### 3. Builder l'Application

```bash
# Sur votre machine locale, builder l'application
npm run build
./mvnw -Pprod clean verify -DskipTests

# Le JAR sera dans target/miabefinance-0.0.1-SNAPSHOT.jar
```

### 4. Transférer sur le Serveur

```bash
# Créer le répertoire d'application
ssh user@votre-serveur "sudo mkdir -p /opt/miabefinance"

# Transférer le JAR
scp target/miabefinance-0.0.1-SNAPSHOT.jar user@votre-serveur:/tmp/
ssh user@votre-serveur "sudo mv /tmp/miabefinance-0.0.1-SNAPSHOT.jar /opt/miabefinance/"
```

### 5. Créer le Service systemd

Créez `/etc/systemd/system/miabefinance.service` :

```ini
[Unit]
Description=MIABEFINANCE Application
After=network.target postgresql.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/miabefinance
ExecStart=/usr/bin/java -Xmx512m -Xms256m -jar miabefinance-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
Restart=always
RestartSec=10

Environment="SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/miabefinance"
Environment="SPRING_DATASOURCE_USERNAME=miabefinance"
Environment="SPRING_DATASOURCE_PASSWORD=VotreMotDePasseSecurise"
Environment="JHIPSTER_SECURITY_AUTHENTICATION_JWT_BASE64_SECRET=VotreCleSecrete"
Environment="FEDAPAY_PUBLIC_KEY=pk_live_VOTRE_CLE"
Environment="FEDAPAY_PRIVATE_KEY=sk_live_VOTRE_CLE"
Environment="FEDAPAY_ENVIRONMENT=live"
Environment="FEDAPAY_CALLBACK_URL=https://votre-domaine.com/api/paiements/webhook"
Environment="FEDAPAY_RETURN_URL=https://votre-domaine.com/#/paiement-succes"

[Install]
WantedBy=multi-user.target
```

### 6. Démarrer le Service

```bash
# Recharger systemd
sudo systemctl daemon-reload

# Démarrer le service
sudo systemctl start miabefinance

# Activer au démarrage
sudo systemctl enable miabefinance

# Vérifier le statut
sudo systemctl status miabefinance

# Voir les logs
sudo journalctl -u miabefinance -f
```

### 7. Configurer Nginx

Créez `/etc/nginx/sites-available/miabefinance` :

```nginx
server {
    listen 80;
    server_name votre-domaine.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # WebSocket support (si nécessaire)
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }
}
```

Activer la configuration :

```bash
sudo ln -s /etc/nginx/sites-available/miabefinance /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### 8. Configurer HTTPS avec Let's Encrypt

```bash
# Installer Certbot
sudo apt install certbot python3-certbot-nginx -y

# Obtenir un certificat SSL
sudo certbot --nginx -d votre-domaine.com

# Le renouvellement automatique est configuré automatiquement
```

### 9. Configurer le Firewall

```bash
# Installer UFW
sudo apt install ufw -y

# Autoriser SSH, HTTP et HTTPS
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# Activer le firewall
sudo ufw enable
```

---

## Configuration de Production

### 1. Variables d'Environnement Critiques

#### Générer une Clé JWT Sécurisée

```bash
# Générer une nouvelle clé JWT (minimum 256 bits)
openssl rand -base64 64
```

Utilisez cette clé pour `JHIPSTER_SECURITY_AUTHENTICATION_JWT_BASE64_SECRET`.

#### Configurer FedaPay

1. Connectez-vous à [FedaPay Dashboard](https://dashboard.fedapay.com/)
2. Allez dans **API > Clés API**
3. Basculez en mode **Production**
4. Copiez vos clés :
   - Clé publique (pk*live*...)
   - Clé privée (sk*live*...)
5. Configurez le webhook :
   - URL : `https://votre-domaine.com/api/paiements/webhook`
   - Événements : Cochez "transaction.approved"

### 2. Optimisations de Performance

#### Ajuster les Paramètres JVM

```bash
# Pour un serveur avec 2 GB RAM
-Xmx1024m -Xms512m -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=512m

# Pour un serveur avec 4 GB RAM
-Xmx2048m -Xms1024m -XX:MetaspaceSize=512m -XX:MaxMetaspaceSize=1024m
```

#### Configuration PostgreSQL

Éditez `/etc/postgresql/14/main/postgresql.conf` :

```conf
shared_buffers = 256MB
effective_cache_size = 1GB
maintenance_work_mem = 64MB
checkpoint_completion_target = 0.9
wal_buffers = 16MB
default_statistics_target = 100
random_page_cost = 1.1
effective_io_concurrency = 200
work_mem = 16MB
min_wal_size = 1GB
max_wal_size = 4GB
```

Redémarrer PostgreSQL :

```bash
sudo systemctl restart postgresql
```

### 3. Sauvegardes Automatiques

Créez `/usr/local/bin/backup-miabefinance.sh` :

```bash
#!/bin/bash

BACKUP_DIR="/var/backups/miabefinance"
DATE=$(date +%Y%m%d_%H%M%S)
DB_NAME="miabefinance"
DB_USER="miabefinance"

# Créer le répertoire de sauvegarde
mkdir -p $BACKUP_DIR

# Sauvegarde de la base de données
pg_dump -U $DB_USER $DB_NAME | gzip > $BACKUP_DIR/db_$DATE.sql.gz

# Supprimer les sauvegardes de plus de 30 jours
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete

echo "Sauvegarde terminée : db_$DATE.sql.gz"
```

Rendre le script exécutable :

```bash
sudo chmod +x /usr/local/bin/backup-miabefinance.sh
```

Configurer un cron job :

```bash
sudo crontab -e

# Ajouter (sauvegarde quotidienne à 2h du matin)
0 2 * * * /usr/local/bin/backup-miabefinance.sh >> /var/log/miabefinance-backup.log 2>&1
```

### 4. Monitoring

#### Installer et Configurer Prometheus (optionnel)

L'application JHipster expose déjà des métriques Prometheus sur `/management/prometheus`.

```bash
# Installer Prometheus
sudo apt install prometheus -y

# Configurer dans /etc/prometheus/prometheus.yml
scrape_configs:
  - job_name: 'miabefinance'
    static_configs:
      - targets: ['localhost:8080']
    metrics_path: '/management/prometheus'
```

### 5. Logs et Dépannage

#### Voir les logs de l'application

```bash
# Logs en temps réel
sudo journalctl -u miabefinance -f

# Derniers 100 logs
sudo journalctl -u miabefinance -n 100

# Logs d'aujourd'hui
sudo journalctl -u miabefinance --since today

# Logs avec erreurs seulement
sudo journalctl -u miabefinance -p err
```

#### Problèmes Courants

**1. L'application ne démarre pas**

```bash
# Vérifier les logs
sudo journalctl -u miabefinance -n 50

# Vérifier PostgreSQL
sudo systemctl status postgresql

# Tester la connexion à la base
psql -h localhost -U miabefinance -d miabefinance
```

**2. Erreur "Out of Memory"**

Augmentez la mémoire JVM :

```bash
# Dans /etc/systemd/system/miabefinance.service
ExecStart=/usr/bin/java -Xmx1024m -Xms512m -jar ...

sudo systemctl daemon-reload
sudo systemctl restart miabefinance
```

**3. FedaPay ne fonctionne pas**

- Vérifiez que vous utilisez les bonnes clés (pk_live, sk_live)
- Vérifiez l'URL du webhook dans le dashboard FedaPay
- Consultez les logs : `sudo journalctl -u miabefinance | grep -i fedapay`

### 6. Mises à Jour

```bash
# 1. Arrêter l'application
sudo systemctl stop miabefinance

# 2. Sauvegarder la base de données
pg_dump -U miabefinance miabefinance > backup_avant_maj.sql

# 3. Transférer le nouveau JAR
scp target/miabefinance-0.0.1-SNAPSHOT.jar user@serveur:/tmp/
ssh user@serveur "sudo mv /tmp/miabefinance-0.0.1-SNAPSHOT.jar /opt/miabefinance/"

# 4. Redémarrer l'application
sudo systemctl start miabefinance

# 5. Vérifier
sudo systemctl status miabefinance
sudo journalctl -u miabefinance -f
```

---

## Checklist de Déploiement

- [ ] PostgreSQL installé et configuré
- [ ] Base de données créée
- [ ] Application buildée en mode production
- [ ] Variables d'environnement configurées
- [ ] Clé JWT sécurisée générée
- [ ] FedaPay configuré avec clés de production
- [ ] Service systemd créé et activé
- [ ] Nginx configuré comme reverse proxy
- [ ] Certificat SSL installé (HTTPS)
- [ ] Firewall configuré
- [ ] Sauvegardes automatiques configurées
- [ ] Monitoring en place
- [ ] Test de l'application réussi
- [ ] Compte administrateur créé

---

## Ressources Utiles

- **JHipster Documentation** : https://www.jhipster.tech/
- **FedaPay Documentation** : https://docs.fedapay.com/
- **Spring Boot Production** : https://docs.spring.io/spring-boot/docs/current/reference/html/deployment.html
- **PostgreSQL Tuning** : https://pgtune.leopard.in.ua/

---

**Version**: 2.0
**Dernière mise à jour**: 2025-12-02
