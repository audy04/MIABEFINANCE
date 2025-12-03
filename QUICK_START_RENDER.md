# 🚀 Déploiement Rapide sur Render

**Mettez votre application en ligne en 5 étapes simples !**

---

## ✅ Étape 1 : Pousser sur GitHub

```bash
git add .
git commit -m "Prêt pour le déploiement"
git push origin master
```

---

## ✅ Étape 2 : Créer un Compte Render

1. Allez sur **[render.com](https://render.com)**
2. Cliquez sur **"Get Started for Free"**
3. Connectez-vous avec **GitHub**
4. Autorisez l'accès à vos repos

---

## ✅ Étape 3 : Déployer avec Blueprint

1. Dans Render, cliquez **"New +"** → **"Blueprint"**
2. Sélectionnez votre repo **MIABEFINANCE**
3. Cliquez **"Apply"**

⏱️ **Temps d'attente : 10-15 minutes**

Render va créer automatiquement :

- Base de données PostgreSQL
- Application web
- Toutes les connexions

---

## ✅ Étape 4 : Configurer FedaPay

Une fois déployé :

1. Allez dans **Dashboard** → **miabefinance** → **Environment**
2. Ajoutez ces variables :

```bash
FEDAPAY_PUBLIC_KEY=pk_sandbox_VOTRE_CLE
FEDAPAY_PRIVATE_KEY=sk_sandbox_VOTRE_CLE
FEDAPAY_CALLBACK_URL=https://votre-app.onrender.com/api/paiements/webhook
FEDAPAY_RETURN_URL=https://votre-app.onrender.com/#/paiement-succes
```

3. Cliquez **"Save Changes"**

> **Note** : Remplacez `votre-app.onrender.com` par votre vraie URL Render

---

## ✅ Étape 5 : Tester l'Application

1. Cliquez sur l'URL fournie
2. Connectez-vous :
   - **Username** : `admin`
   - **Password** : `admin`

⚠️ **Changez ce mot de passe immédiatement !**

---

## 🎉 C'est Tout !

Votre application est en ligne !

### Prochaines Étapes

- [ ] Créer un compte gérant
- [ ] Créer une agence
- [ ] Créer un agent
- [ ] Tester un paiement

### Documentation Complète

📖 Consultez **[RENDER_DEPLOYMENT.md](./RENDER_DEPLOYMENT.md)** pour :

- Monitoring et logs
- Dépannage
- Backups
- Passage en production
- Upgrade vers plan payant

---

## ⚡ Limitations Plan Gratuit

| Limite             | Description                                |
| ------------------ | ------------------------------------------ |
| 🗄️ Base de données | 1 GB, expire après 90 jours                |
| 💤 Veille          | App s'endort après 15 min d'inactivité     |
| ⏱️ Réveil          | 30-60 secondes au premier accès            |
| 💾 RAM             | 512 MB                                     |
| 🔍 Elasticsearch   | Non disponible (désactivé automatiquement) |

**Solution** : Upgrade à $14/mois pour une app toujours active avec backups

---

## 🆘 Besoin d'Aide ?

- 📖 Documentation complète : [RENDER_DEPLOYMENT.md](./RENDER_DEPLOYMENT.md)
- 🌐 Render Docs : https://render.com/docs
- 💳 FedaPay Docs : https://docs.fedapay.com/

---

**Bon déploiement ! 🚀**
