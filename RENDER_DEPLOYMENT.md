# Déploiement sur Render - Guide Rapide 🚀

## Étapes de Déploiement

### 1️⃣ Préparer votre Code

```bash
# Assurez-vous que tout est commité
git add .
git commit -m "Préparation pour déploiement Render"

# Poussez sur GitHub (si pas déjà fait)
git push origin master
```

### 2️⃣ Créer un Compte Render

1. Allez sur [https://render.com](https://render.com)
2. Cliquez sur **"Get Started for Free"**
3. Connectez-vous avec votre compte **GitHub**
4. Autorisez Render à accéder à vos repositories

### 3️⃣ Déployer avec Blueprint (Automatique) ⭐ RECOMMANDÉ

#### Option A : Via l'interface Render

1. Dans le dashboard Render, cliquez sur **"New +"** → **"Blueprint"**
2. Sélectionnez votre repository **MIABEFINANCE**
3. Render détectera automatiquement le fichier `render.yaml`
4. Cliquez sur **"Apply"**

Render va créer automatiquement :

- ✅ Base de données PostgreSQL
- ✅ Service web avec votre application
- ✅ Toutes les connexions entre les services

#### Option B : Via le bouton de déploiement

Ajoutez ce badge à votre README.md :

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy)

### 4️⃣ Configurer les Variables Sensibles

Après le déploiement, ajoutez les variables manquantes :

1. Allez dans **Dashboard** → **miabefinance** (service web)
2. Cliquez sur **"Environment"**
3. Ajoutez ces variables :

```bash
# FedaPay - Mode Sandbox pour tests
FEDAPAY_PUBLIC_KEY=pk_sandbox_VOTRE_CLE_PUBLIQUE
FEDAPAY_PRIVATE_KEY=sk_sandbox_VOTRE_CLE_PRIVEE
FEDAPAY_CALLBACK_URL=https://miabefinance.onrender.com/api/paiements/webhook
FEDAPAY_RETURN_URL=https://miabefinance.onrender.com/#/paiement-succes
```

> **Note** : L'URL sera différente. Render vous donnera une URL du type `https://miabefinance-xxx.onrender.com`

4. Cliquez sur **"Save Changes"**
5. Le service redémarrera automatiquement

### 5️⃣ Vérifier le Déploiement

Le déploiement prend **10-15 minutes** la première fois.

Vous pouvez suivre la progression dans **"Logs"** :

- 📦 Installation des dépendances
- 🔨 Build de l'application
- 🚀 Démarrage du serveur

Une fois terminé, vous verrez **"Live"** en vert ✅

### 6️⃣ Accéder à votre Application

1. Cliquez sur l'URL fournie (ex: `https://miabefinance-xxx.onrender.com`)
2. L'application peut mettre **30-60 secondes** à démarrer la première fois (plan gratuit)

### 7️⃣ Se Connecter

Utilisez le compte admin par défaut :

- **Username** : `admin`
- **Password** : `admin`

⚠️ **IMPORTANT** : Changez ce mot de passe immédiatement après la première connexion !

---

## Configuration Post-Déploiement

### Configurer FedaPay

1. Connectez-vous à [FedaPay Dashboard](https://dashboard.fedapay.com/)
2. Allez dans **API** → **Webhooks**
3. Ajoutez votre URL de webhook :
   ```
   https://votre-app.onrender.com/api/paiements/webhook
   ```
4. Cochez l'événement : **"transaction.approved"**
5. Sauvegardez

### Passer en Mode Production

Quand vous êtes prêt pour la production :

1. Dans FedaPay, passez en mode **Live**
2. Copiez vos nouvelles clés (pk_live et sk_live)
3. Dans Render, mettez à jour les variables :
   ```bash
   FEDAPAY_PUBLIC_KEY=pk_live_VOTRE_CLE
   FEDAPAY_PRIVATE_KEY=sk_live_VOTRE_CLE
   FEDAPAY_ENVIRONMENT=live
   ```

---

## Limitations du Plan Gratuit

### Base de Données PostgreSQL

- ✅ 1 GB de stockage
- ⚠️ **Expire après 90 jours** (upgrade requis)
- ❌ Pas de backups automatiques
- ✅ Suffisant pour démarrer et tester

### Service Web

- ✅ 750 heures/mois (suffisant pour un mois complet)
- ⚠️ **S'endort après 15 min d'inactivité**
- ⏱️ Temps de réveil : 30-60 secondes
- ✅ 512 MB RAM
- ✅ Build automatique à chaque push Git

### Elasticsearch

- ❌ Non disponible en gratuit
- ✅ Désactivé automatiquement via `render.yaml`
- ℹ️ La recherche fonctionnera mais sans Elasticsearch

---

## Mises à Jour Automatiques

Chaque fois que vous poussez sur GitHub :

```bash
# 1. Faire vos modifications
git add .
git commit -m "Nouvelle fonctionnalité"

# 2. Pousser sur GitHub
git push origin master

# 3. Render détecte et redéploie automatiquement ! 🎉
```

Vous pouvez suivre le redéploiement dans les logs Render.

---

## Monitoring et Logs

### Voir les Logs en Temps Réel

1. Dashboard Render → Votre service
2. Onglet **"Logs"**
3. Les logs s'affichent en temps réel

### Vérifier la Santé de l'Application

Accédez à : `https://votre-app.onrender.com/management/health`

Vous devriez voir :

```json
{
  "status": "UP"
}
```

---

## Dépannage

### ❌ Erreur "Out of Memory"

**Solution** : La variable `JAVA_TOOL_OPTIONS=-Xmx512m` est déjà configurée dans `render.yaml`

### ❌ Application ne démarre pas

**Vérifiez les logs** :

1. Recherchez des erreurs de connexion à la base
2. Vérifiez que toutes les variables d'environnement sont définies

**Solution commune** : Assurez-vous que l'URL de la base commence par `jdbc:postgresql://`

### ⏱️ Application lente au premier accès

**Normal !** Le plan gratuit met l'app en veille après 15 minutes.

- Première requête : 30-60 secondes
- Requêtes suivantes : instantanées

**Solutions** :

- Utilisez un service de ping (ex: UptimeRobot) pour garder l'app active
- Passez au plan payant ($7/mois) pour une app toujours active

### ❌ Webhook FedaPay ne fonctionne pas

1. Vérifiez l'URL du webhook dans FedaPay Dashboard
2. Elle doit correspondre exactement à votre URL Render
3. Testez avec : `https://votre-app.onrender.com/api/paiements/webhook`
4. Consultez les logs Render pour voir les requêtes entrantes

---

## Backup de la Base de Données

⚠️ **Plan gratuit = pas de backup automatique**

### Backup Manuel

```bash
# Via l'interface Render
1. Dashboard → PostgreSQL → Snapshots
2. Cliquez sur "Create Snapshot"
3. Téléchargez le fichier SQL
```

### Automatiser les Backups (Recommandé)

Créez un cron job externe qui appelle :

```bash
curl https://api.render.com/v1/... # Utiliser l'API Render
```

Ou passez au plan payant ($7/mois) avec backups automatiques quotidiens.

---

## Upgrade vers Plan Payant

### Quand upgrade ?

- Base de données > 1 GB
- Besoin de backups automatiques
- Application toujours active (pas de veille)
- Plus de 750h/mois
- Support prioritaire

### Prix

| Service         | Gratuit       | Payant   |
| --------------- | ------------- | -------- |
| **Web Service** | $0            | $7/mois  |
| **PostgreSQL**  | $0 (90 jours) | $7/mois  |
| **Total**       | $0            | $14/mois |

Plan payant inclut :

- ✅ Pas de veille
- ✅ Backups automatiques
- ✅ Plus de RAM
- ✅ Support prioritaire

---

## Checklist de Déploiement

- [ ] Code poussé sur GitHub
- [ ] Compte Render créé et connecté à GitHub
- [ ] Blueprint déployé via render.yaml
- [ ] Variables FedaPay configurées
- [ ] Application accessible via l'URL Render
- [ ] Connexion avec admin/admin réussie
- [ ] Mot de passe admin changé
- [ ] Webhook FedaPay configuré
- [ ] Test de paiement réussi
- [ ] Compte gérant créé
- [ ] Première agence créée
- [ ] Premier agent créé

---

## Ressources

- **Render Documentation** : https://render.com/docs
- **Render Status** : https://status.render.com/
- **FedaPay Docs** : https://docs.fedapay.com/
- **Support Render** : support@render.com

---

## Passer à la Production (Plus tard)

Quand votre application est prête pour la vraie production :

1. **Domaine Personnalisé**

   - Achetez un domaine (ex: miabefinance.com)
   - Configurez-le dans Render (Settings → Custom Domain)
   - Certificat SSL automatique

2. **Mode Production FedaPay**

   - Passez en mode Live
   - Mettez à jour les clés API
   - Configurez le nouveau webhook

3. **Upgrade Plans**

   - Web Service : $7/mois
   - PostgreSQL : $7/mois
   - Total : $14/mois pour une app professionnelle

4. **Ajouter Elasticsearch**
   - Utilisez un service externe (Elastic Cloud, Bonsai)
   - Ou déployez sur un autre serveur

---

**Prêt à déployer ? Suivez les étapes et vous aurez votre application en ligne dans 15 minutes ! 🎉**

**Questions ?** Consultez la section Dépannage ou les logs Render.
