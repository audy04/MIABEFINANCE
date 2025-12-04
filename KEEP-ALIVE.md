# Guide Keep-Alive pour Miabefinance

## Problème

Le plan gratuit de Render met automatiquement les services en veille après **15 minutes d'inactivité**.
Ce guide présente plusieurs solutions pour maintenir votre application active.

---

## Solution 1 : Script Node.js Local (Recommandé pour développement)

### Avantages

- ✅ Simple à utiliser
- ✅ Fonctionne tant que votre ordinateur est allumé
- ✅ Statistiques en temps réel
- ✅ Aucune configuration externe

### Utilisation

#### Option A : Double-clic (Windows)

1. Double-cliquez sur `start-keep-alive.bat`
2. Le script s'exécutera et pingera l'application toutes les 10 minutes
3. Appuyez sur `Ctrl+C` pour arrêter

#### Option B : Ligne de commande

```bash
node keep-alive.js
```

### Limitations

- ⚠️ Nécessite que votre ordinateur reste allumé
- ⚠️ S'arrête si vous fermez la fenêtre

---

## Solution 2 : GitHub Actions (Recommandé pour production)

### Avantages

- ✅ Entièrement automatique
- ✅ Gratuit avec GitHub
- ✅ Fonctionne 24/7 sans intervention
- ✅ Ne nécessite pas que votre ordinateur soit allumé

### Installation

Le workflow est déjà configuré dans `.github/workflows/keep-alive.yml`

1. **Poussez le fichier vers GitHub :**

   ```bash
   git add .github/workflows/keep-alive.yml
   git commit -m "Ajout: Workflow GitHub Actions pour keep-alive"
   git push origin master
   ```

2. **Activez les Actions GitHub (si pas déjà fait) :**

   - Allez sur votre repo GitHub
   - Cliquez sur l'onglet "Actions"
   - Si demandé, activez les workflows

3. **Vérification :**
   - Dans l'onglet "Actions", vous verrez "Keep Render Service Alive"
   - Le workflow s'exécutera automatiquement toutes les 10 minutes
   - Vous pouvez aussi le lancer manuellement avec "Run workflow"

### Limitations

- ⚠️ Délai de 3-10 minutes sur GitHub Actions (pas toujours exactement 10 minutes)
- ⚠️ Limité à 2000 minutes/mois sur le plan gratuit GitHub (mais largement suffisant)

---

## Solution 3 : Services externes (Recommandé pour usage intensif)

### Option A : UptimeRobot (Gratuit)

1. Créez un compte sur [uptimerobot.com](https://uptimerobot.com)
2. Ajoutez un nouveau moniteur :
   - **Type :** HTTP(s)
   - **URL :** `https://miabefinance.onrender.com/management/health`
   - **Intervalle :** 5 minutes (minimum gratuit)
3. UptimeRobot pingera automatiquement votre application

**Avantages supplémentaires :**

- ✅ Alertes email si l'application tombe
- ✅ Statistiques de disponibilité
- ✅ Page de statut publique

### Option B : Cron-job.org (Gratuit)

1. Créez un compte sur [cron-job.org](https://cron-job.org)
2. Créez un nouveau cron job :
   - **URL :** `https://miabefinance.onrender.com/management/health`
   - **Intervalle :** Toutes les 10 minutes
3. Le service pingera automatiquement votre application

### Option C : Pingdom (Gratuit avec limitations)

Similar à UptimeRobot mais avec une interface différente.

---

## Comparaison des solutions

| Solution       | Automatique | Gratuit | Nécessite PC allumé | Fiabilité  |
| -------------- | ----------- | ------- | ------------------- | ---------- |
| Script Node.js | Non         | Oui     | Oui                 | ⭐⭐⭐     |
| GitHub Actions | Oui         | Oui     | Non                 | ⭐⭐⭐⭐   |
| UptimeRobot    | Oui         | Oui     | Non                 | ⭐⭐⭐⭐⭐ |
| Cron-job.org   | Oui         | Oui     | Non                 | ⭐⭐⭐⭐⭐ |

---

## Recommandations

### Pour le développement

Utilisez le **script Node.js local** (`start-keep-alive.bat`) pendant que vous travaillez.

### Pour la production / usage permanent

Utilisez **GitHub Actions** OU **UptimeRobot** :

- **GitHub Actions** : Si vous voulez tout gérer depuis votre repository
- **UptimeRobot** : Si vous voulez aussi des alertes et statistiques de disponibilité

### Combinaison optimale

Utilisez **GitHub Actions + UptimeRobot** ensemble :

- GitHub Actions maintient l'application active
- UptimeRobot vous alerte en cas de problème

---

## Dépannage

### Le script Node.js ne démarre pas

```bash
# Vérifiez que Node.js est installé
node --version

# Si pas installé, téléchargez depuis nodejs.org
```

### GitHub Actions ne s'exécute pas

1. Vérifiez que le fichier est dans `.github/workflows/`
2. Vérifiez que les Actions sont activées dans les paramètres du repo
3. Allez dans l'onglet "Actions" et regardez les logs

### L'application se met quand même en veille

- Vérifiez que le ping arrive bien (consultez les logs Render)
- Assurez-vous que l'intervalle est inférieur à 15 minutes
- Vérifiez que l'endpoint `/management/health` répond correctement

---

## Notes importantes

⚠️ **Plan gratuit Render :**

- 750 heures/mois maximum
- Si vous maintenez l'app active 24/7, vous utiliserez ~720 heures/mois
- Reste donc environ 30 heures de marge

💡 **Astuce :** Si vous n'avez pas besoin de l'application la nuit, configurez GitHub Actions
pour ne s'exécuter que pendant les heures de travail en modifiant le cron dans le workflow.

---

## Support

Si vous rencontrez des problèmes, vérifiez :

1. Les logs de l'application sur Render
2. Les logs du workflow sur GitHub Actions (onglet "Actions")
3. Les statistiques sur UptimeRobot (si utilisé)
