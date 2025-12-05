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

## 🔄 Configuration du retour après paiement

### URL de retour (return_url)

Après avoir effectué un paiement sur FedaPay, le client est automatiquement redirigé vers votre application.

**Configuration actuelle :**

```yaml
return-url: https://miabefinance.onrender.com/#/dashboard-client
```

Le client sera redirigé vers son **dashboard** après le paiement (réussi ou échoué).

### Personnaliser l'URL de retour

Si vous voulez rediriger vers une autre page :

1. **Vers la page de confirmation de paiement :**

   ```
   FEDAPAY_RETURN_URL=https://miabefinance.onrender.com/#/paiement-succes
   ```

2. **Vers les tontines du client :**

   ```
   FEDAPAY_RETURN_URL=https://miabefinance.onrender.com/#/tontine
   ```

3. **Vers le tableau de bord (actuel) :**
   ```
   FEDAPAY_RETURN_URL=https://miabefinance.onrender.com/#/dashboard-client
   ```

**Note :** Le `return_url` est utilisé pour rediriger l'utilisateur dans son navigateur. Le `callback_url` (webhook) est utilisé pour notifier votre serveur du statut du paiement et mettre à jour la base de données.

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

### 🚨 CRITIQUE : Ne JAMAIS mettre les clés dans application.yml ou application-prod.yml

**❌ MAUVAIS (NE JAMAIS FAIRE) :**

```yaml
application:
  fedapay:
    public-key: pk_live_VotreVraieCle
    private-key: sk_live_VotreVraieCle
```

**✅ CORRECT :**

```yaml
application:
  fedapay:
    public-key: ${FEDAPAY_PUBLIC_KEY:pk_sandbox_YOUR_PUBLIC_KEY}
    private-key: ${FEDAPAY_PRIVATE_KEY:sk_sandbox_YOUR_PRIVATE_KEY}
```

Les clés doivent **UNIQUEMENT** être dans les **variables d'environnement** sur Render, JAMAIS dans les fichiers de code !

### ✅ Bonnes pratiques

- **Ne JAMAIS committer les clés dans Git**
- **Ne JAMAIS écrire les clés dans les fichiers .yml ou .properties**
- **Ne JAMAIS partager les clés privées** (sk\_...) par email, chat, ou n'importe quel moyen
- **TOUJOURS utiliser des variables d'environnement** configurées sur Render
- **Utiliser sandbox en développement**, live en production uniquement
- **Révoquer IMMÉDIATEMENT les clés** si elles sont exposées

### ❌ Mauvaises pratiques

- ❌ Écrire les clés directement dans `application.yml` ou `application-prod.yml`
- ❌ Partager les clés par email, chat, ou message
- ❌ Utiliser les clés live en développement
- ❌ Committer un fichier `.env` avec les clés
- ❌ Mettre les clés dans des variables par défaut (la partie après `:` dans `${VAR:default}`)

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
