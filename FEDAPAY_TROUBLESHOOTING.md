# Guide de dépannage FedaPay

## Problème actuel

Erreur d'authentification 401 avec FedaPay API.

## Étapes de vérification

### 1. Vérifier vos clés API FedaPay

Connectez-vous à votre compte FedaPay (https://fedapay.com) et vérifiez:

1. **Clé publique** (commence par `pk_`):

   - Clé actuelle dans votre config: `pk_live_Vnnls_vIObgAvtMQK4u_Iq8D`

2. **Clé secrète** (commence par `sk_`):

   - Clé actuelle dans votre config: `sk_live_s5UpSrod4HlHTwAb5yygs4v9`

3. **Environnement**:
   - Actuel: `live` (production)
   - Alternative pour tests: `sandbox` (test)

### 2. Tester l'API FedaPay avec curl

Ouvrez un terminal et testez avec curl:

```bash
# Test avec vos clés (remplacez sk_live_... par votre vraie clé secrète)
curl -X POST https://api.fedapay.com/v1/transactions \
  -H "Authorization: Basic $(echo -n 'sk_live_s5UpSrod4HlHTwAb5yygs4v9:' | base64)" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Test payment",
    "amount": 1000,
    "currency": {"iso": "XOF"},
    "customer": {
      "firstname": "Jean",
      "lastname": "Dupont",
      "phone_number": "90123456"
    }
  }'
```

Si vous obtenez une erreur 401, cela signifie que:

- Votre clé secrète n'est pas valide
- Votre compte FedaPay n'est pas activé
- Vous n'avez pas les bonnes permissions

### 3. Vérifier avec l'environnement sandbox

Si vous voulez tester sans utiliser de vraies transactions, changez dans `application-dev.yml`:

```yaml
application:
  fedapay:
    public-key: pk_sandbox_VOTRE_CLE_SANDBOX
    private-key: sk_sandbox_VOTRE_CLE_SANDBOX
    environment: sandbox # Changez de 'live' à 'sandbox'
    callback-url: http://localhost:8080/api/paiements/webhook
```

URL de test: https://sandbox-api.fedapay.com

### 4. Problèmes courants

#### Erreur 401 - Authentification échouée

**Causes possibles:**

- Clé API incorrecte ou expirée
- Compte FedaPay pas encore activé
- Utilisez des clés sandbox avec l'URL live (ou vice-versa)
- Espace ou caractère spécial dans la clé API

**Solutions:**

1. Vérifiez que vos clés sont exactement comme dans votre dashboard FedaPay
2. Assurez-vous qu'il n'y a pas d'espaces avant/après les clés dans le fichier YAML
3. Vérifiez que votre compte FedaPay est activé et vérifié
4. Essayez de régénérer vos clés API depuis le dashboard

#### Format d'authentification

FedaPay utilise l'authentification HTTP Basic avec:

- **Username**: Votre clé secrète (sk_live_xxx ou sk_sandbox_xxx)
- **Password**: Vide (juste un ":")
- **Format**: `Authorization: Basic base64(sk_xxx:)`

### 5. Vérification de la configuration Spring Boot

Vérifiez les logs au démarrage de l'application. Vous devriez voir:

```
Using FedaPay private key: sk_live_s5***
Authorization header set: Basic c2tfbGl2ZV9...***
```

Si vous voyez `null` ou une autre valeur, la configuration n'est pas chargée correctement.

### 6. Contacter le support FedaPay

Si le problème persiste:

1. Email: support@fedapay.com
2. Vérifiez le statut de votre compte sur https://fedapay.com
3. Assurez-vous que votre compte est bien en mode "Production" si vous utilisez des clés live

### 7. Alternative temporaire - Mode Sandbox

Pour tester sans attendre la validation de votre compte:

1. Utilisez les clés sandbox depuis votre dashboard
2. Changez `environment: sandbox` dans application-dev.yml
3. Les transactions seront simulées (pas de vrai argent)

## Prochaines étapes

1. **Essayez le test curl ci-dessus** pour vérifier si vos clés fonctionnent
2. **Vérifiez les nouveaux logs** après avoir redémarré l'application
3. **Si curl fonctionne mais pas l'app**, le problème est dans le code
4. **Si curl ne fonctionne pas**, le problème est avec vos credentials FedaPay

## Logs à vérifier

Après avoir effectué un paiement, recherchez dans les logs:

```
Using FedaPay private key: sk_live_xxx***
Authorization header set: Basic xxx***
```

Ces logs vous diront exactement quelle clé est utilisée et comment elle est encodée.
