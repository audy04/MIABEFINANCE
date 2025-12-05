# Configuration FedaPay

Ce document explique comment configurer FedaPay pour activer les paiements dans l'application MIABEFINANCE.

## 📋 Problème rencontré

**Erreur :**

```
401 Unauthorized on POST request for "https://sandbox-api.fedapay.com/v1/transactions"
{"message":"Erreur d'authentification.","errors":{},"model":null}
```

**Cause :**
Les clés API FedaPay ne sont pas configurées correctement. L'application utilise des valeurs de placeholder (`pk_sandbox_YOUR_PUBLIC_KEY` et `sk_sandbox_YOUR_PRIVATE_KEY`) au lieu de vraies clés API.

---

## 🔑 Étape 1 : Obtenir les clés API FedaPay

### Environnement Sandbox (Test)

1. **Créer un compte sandbox FedaPay :**

   - Allez sur https://sandbox.fedapay.com/
   - Créez un compte développeur gratuit
   - Confirmez votre email

2. **Obtenir les clés API :**
   - Connectez-vous au dashboard sandbox
   - Allez dans **Paramètres** → **API Keys** (ou **Clés API**)
   - Vous verrez deux types de clés :
     - **Clé publique (Public Key)** : Commence par `pk_sandbox_...`
     - **Clé privée (Private Key)** : Commence par `sk_sandbox_...`
   - **Important :** Copiez et sauvegardez ces clés dans un endroit sécurisé

### Environnement Production (Live)

⚠️ **Attention :** N'utilisez l'environnement live qu'après avoir testé en sandbox !

1. **Créer un compte production FedaPay :**

   - Allez sur https://fedapay.com/
   - Créez un compte business
   - Complétez la vérification KYC (Know Your Customer)

2. **Obtenir les clés API production :**
   - Connectez-vous au dashboard production
   - Allez dans **Paramètres** → **API Keys**
   - Les clés production commencent par :
     - Clé publique : `pk_live_...`
     - Clé privée : `sk_live_...`

---

## ⚙️ Étape 2 : Configurer les clés sur Render

### Via le Dashboard Render

1. **Accéder aux variables d'environnement :**

   - Connectez-vous à https://dashboard.render.com/
   - Sélectionnez votre service **miabefinance**
   - Allez dans **Environment** (dans le menu de gauche)

2. **Ajouter les variables d'environnement :**

   Cliquez sur **Add Environment Variable** et ajoutez chacune des variables suivantes :

   | Nom de la variable     | Valeur                                                    | Description                     |
   | ---------------------- | --------------------------------------------------------- | ------------------------------- |
   | `FEDAPAY_PUBLIC_KEY`   | `pk_sandbox_VOTRE_CLE_PUBLIQUE`                           | Votre clé publique FedaPay      |
   | `FEDAPAY_PRIVATE_KEY`  | `sk_sandbox_VOTRE_CLE_PRIVEE`                             | Votre clé privée FedaPay        |
   | `FEDAPAY_ENVIRONMENT`  | `sandbox`                                                 | Environnement (sandbox ou live) |
   | `FEDAPAY_CALLBACK_URL` | `https://miabefinance.onrender.com/api/paiements/webhook` | URL de callback pour webhooks   |
   | `FEDAPAY_RETURN_URL`   | `https://miabefinance.onrender.com/#/paiement-succes`     | URL de retour après paiement    |

3. **Sauvegarder les modifications :**
   - Cliquez sur **Save Changes**
   - Render redémarrera automatiquement votre application
   - Attendez quelques minutes que le déploiement se termine

### Via render.yaml (Optionnel)

Si vous utilisez un fichier `render.yaml` pour la configuration :

```yaml
services:
  - type: web
    name: miabefinance
    env: docker
    envVars:
      - key: FEDAPAY_PUBLIC_KEY
        sync: false
      - key: FEDAPAY_PRIVATE_KEY
        sync: false
      - key: FEDAPAY_ENVIRONMENT
        value: sandbox
      - key: FEDAPAY_CALLBACK_URL
        value: https://miabefinance.onrender.com/api/paiements/webhook
      - key: FEDAPAY_RETURN_URL
        value: https://miabefinance.onrender.com/#/paiement-succes
```

⚠️ **Attention :** Ne commitez JAMAIS les clés API dans Git ! Utilisez `sync: false` et configurez les clés directement dans le dashboard Render.

---

## 🧪 Étape 3 : Tester la configuration

### 1. Vérifier que l'application a redémarré

Attendez que Render termine le redéploiement. Vous verrez un message "Deploy live" dans les logs.

### 2. Tester un paiement

1. Connectez-vous à l'application en tant que **client**
2. Allez dans **Tontines** → **Mes Tontines**
3. Sélectionnez une tontine et cliquez sur **Effectuer un paiement**
4. Remplissez le formulaire de paiement
5. Cliquez sur **Payer**

Si la configuration est correcte, vous serez redirigé vers la page de paiement FedaPay.

### 3. Tester avec les numéros de test FedaPay

En environnement sandbox, utilisez les numéros de test suivants :

| Opérateur        | Numéro de test | Résultat        |
| ---------------- | -------------- | --------------- |
| MTN Mobile Money | `+22997000001` | Paiement réussi |
| Moov Money       | `+22996000001` | Paiement réussi |
| MTN Mobile Money | `+22997000002` | Paiement échoué |

**Note :** Ces numéros simulent des paiements réels sans débiter de vrais comptes.

### 4. Vérifier les logs

Pour vérifier que l'authentification fonctionne, regardez les logs Render :

```bash
# Si tout va bien, vous verrez :
FedaPay Authentication configured with Bearer token for environment: sandbox
Transaction FedaPay créée avec succès: 12345

# Si l'erreur persiste, vous verrez :
401 Unauthorized: "Erreur d'authentification."
```

---

## 🔒 Sécurité des clés API

### ✅ Bonnes pratiques

- **Ne jamais committer les clés dans Git**
- **Ne jamais partager les clés privées** (sk\_...)
- **Utiliser des variables d'environnement** pour toutes les clés
- **Utiliser sandbox en développement**, live en production uniquement
- **Régénérer les clés** si elles sont exposées

### ❌ Mauvaises pratiques

- ❌ Écrire les clés directement dans `application.yml`
- ❌ Partager les clés par email ou chat
- ❌ Utiliser les clés live en développement
- ❌ Committer un fichier `.env` avec les clés

---

## 🐛 Dépannage

### Erreur 401 : "Erreur d'authentification"

**Causes possibles :**

1. Clés API incorrectes ou expirées
2. Variables d'environnement non configurées sur Render
3. Application non redémarrée après configuration

**Solutions :**

1. Vérifiez que les clés commencent bien par `pk_sandbox_` et `sk_sandbox_`
2. Vérifiez que les variables d'environnement sont bien configurées sur Render
3. Redémarrez manuellement l'application depuis le dashboard Render

### Erreur 404 : "Not Found"

**Cause :** L'endpoint API est incorrect

**Solution :** Vérifiez que vous utilisez le bon environnement :

- Sandbox : `https://sandbox-api.fedapay.com`
- Live : `https://api.fedapay.com`

### Le callback/webhook ne fonctionne pas

**Causes possibles :**

1. L'URL de callback n'est pas accessible publiquement
2. FedaPay n'arrive pas à joindre votre serveur

**Solutions :**

1. Vérifiez que votre application Render est bien déployée et accessible
2. Testez manuellement l'URL : `https://miabefinance.onrender.com/api/paiements/webhook`
3. Vérifiez les logs Render pour voir si les webhooks arrivent

---

## 🚀 Passer en production

Quand vous êtes prêt à accepter de vrais paiements :

### 1. Obtenir les clés live FedaPay

1. Complétez la vérification KYC sur https://fedapay.com/
2. Obtenez vos clés live depuis le dashboard

### 2. Mettre à jour les variables d'environnement Render

Changez les variables suivantes :

```
FEDAPAY_PUBLIC_KEY=pk_live_VOTRE_CLE_PUBLIQUE_LIVE
FEDAPAY_PRIVATE_KEY=sk_live_VOTRE_CLE_PRIVEE_LIVE
FEDAPAY_ENVIRONMENT=live
```

### 3. Tester avec un petit montant réel

Avant de lancer officiellement, testez avec un petit montant (100 FCFA par exemple) pour vous assurer que tout fonctionne.

---

## 📝 Résumé des étapes

1. ✅ Créer un compte FedaPay sandbox → https://sandbox.fedapay.com/
2. ✅ Copier les clés API depuis le dashboard
3. ✅ Configurer les variables d'environnement sur Render
4. ✅ Redémarrer l'application sur Render
5. ✅ Tester un paiement avec les numéros de test
6. ✅ Vérifier les logs pour confirmer que l'authentification fonctionne

---

## 🔗 Ressources utiles

- **Documentation FedaPay :** https://docs.fedapay.com/
- **Dashboard Sandbox :** https://sandbox.fedapay.com/
- **Dashboard Production :** https://fedapay.com/
- **Support FedaPay :** support@fedapay.com

---

## 💡 Note importante

Les modifications apportées à `application-prod.yml` permettent maintenant de configurer FedaPay via des variables d'environnement. Les valeurs par défaut (avec les placeholders) ne seront utilisées que si les variables d'environnement ne sont pas définies.

**Configuration dans le code :**

```yaml
application:
  fedapay:
    public-key: ${FEDAPAY_PUBLIC_KEY:pk_sandbox_YOUR_PUBLIC_KEY}
    private-key: ${FEDAPAY_PRIVATE_KEY:sk_sandbox_YOUR_PRIVATE_KEY}
    environment: ${FEDAPAY_ENVIRONMENT:sandbox}
```

La syntaxe `${VAR:default}` signifie : utiliser la variable d'environnement `VAR`, sinon utiliser la valeur `default`.
