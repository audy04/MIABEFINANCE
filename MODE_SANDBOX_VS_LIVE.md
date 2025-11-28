# Mode Sandbox vs Live - FedaPay

## Configuration actuelle: MODE SANDBOX ✓

Votre application utilise maintenant les clés **sandbox** (test) de FedaPay.

## Qu'est-ce que le mode Sandbox?

Le mode **sandbox** est un environnement de test qui permet de:

- ✅ Tester toutes les fonctionnalités sans argent réel
- ✅ Simuler des paiements réussis et échoués
- ✅ Développer et déboguer votre application
- ✅ **Aucune validation de compte requise**
- ❌ Les paiements ne sont PAS réels
- ❌ Ne fonctionne PAS avec de vrais numéros Mobile Money

## Configuration actuelle

```yaml
application:
  fedapay:
    public-key: pk_sandbox_iQOQMgjXF5gMKRI56u5_9Z6Y
    private-key: sk_sandbox_tN-JL0tL40yN3bAsSGN-kUKa
    environment: sandbox
    callback-url: http://localhost:8080/api/paiements/webhook
```

**API utilisée**: https://sandbox-api.fedapay.com

## Comment tester en mode Sandbox

### 1. Effectuez un paiement depuis votre application

1. Connectez-vous comme client
2. Allez dans "Paiements" → "Effectuer un dépôt"
3. Sélectionnez une tontine
4. Entrez un montant (ex: 5000 FCFA)
5. Entrez un numéro de téléphone (n'importe quel numéro format: 90123456)
6. Cliquez sur "Payer avec FedaPay"

### 2. Que se passe-t-il?

En mode sandbox:

- La transaction est créée avec un statut "EN_ATTENTE"
- **AUCUN vrai paiement n'est effectué**
- Vous pouvez simuler un succès ou un échec depuis le dashboard FedaPay sandbox

### 3. Vérifier le statut

Vous pouvez vérifier le statut de votre paiement:

1. Dashboard FedaPay: https://sandbox.fedapay.com
2. Dans votre application: "Historique des paiements"

## Numéros de test

En mode sandbox, vous pouvez utiliser n'importe quel numéro. Exemples:

- `90123456` - Simulation de paiement
- `91234567` - Simulation de paiement
- `70123456` - Simulation de paiement

Ces numéros ne déclencheront AUCUN paiement réel.

## Passer en mode LIVE (Production)

**⚠️ NE PAS faire avant que votre compte soit validé!**

Quand votre compte FedaPay sera validé:

### 1. Récupérez vos vraies clés

Dashboard FedaPay → Paramètres → Clés API → **Clés Live**

### 2. Modifiez application-dev.yml

```yaml
application:
  fedapay:
    public-key: pk_live_VOTRE_VRAIE_CLE_PUBLIQUE
    private-key: sk_live_VOTRE_VRAIE_CLE_SECRETE
    environment: live # ← Changez à 'live'
    callback-url: https://VOTRE_DOMAINE.com/api/paiements/webhook
```

**Important**:

- Utilisez HTTPS en production (pas HTTP)
- Configurez un vrai nom de domaine
- Ne commitez JAMAIS vos clés live dans Git!

### 3. Redémarrez l'application

Les paiements utiliseront alors de **vraies transactions** avec de l'argent réel.

## Différences Sandbox vs Live

| Caractéristique   | Sandbox                        | Live                     |
| ----------------- | ------------------------------ | ------------------------ |
| Argent réel       | ❌ Non                         | ✅ Oui                   |
| Validation compte | ❌ Pas nécessaire              | ✅ Obligatoire           |
| URL API           | sandbox-api.fedapay.com        | api.fedapay.com          |
| Clés              | pk_sandbox_xxx, sk_sandbox_xxx | pk_live_xxx, sk_live_xxx |
| Mobile Money      | Simulé                         | Réel (T-Money, Flooz)    |
| Frais             | ❌ Aucun                       | ✅ ~2-3% par transaction |

## Activer votre compte Live

Pour utiliser les vraies clés:

1. **Complétez votre profil** sur https://fedapay.com

   - Informations d'entreprise
   - Documents d'identité
   - RIB/Compte bancaire

2. **Attendez la validation** (généralement 1-5 jours ouvrables)

3. **Récupérez vos clés live** depuis le dashboard

4. **Configurez le callback URL en HTTPS**

## Sécurité

### En développement (Sandbox) ✓ Actuel

- Clés dans `application-dev.yml` ✓
- HTTP localhost ✓
- Logs détaillés ✓

### En production (Live) ⚠️

- **NE JAMAIS** committer les clés live dans Git
- Utiliser des variables d'environnement:
  ```bash
  export FEDAPAY_PRIVATE_KEY=sk_live_xxx
  export FEDAPAY_PUBLIC_KEY=pk_live_xxx
  ```
- Utiliser HTTPS obligatoirement
- Désactiver les logs sensibles

## Prochaines étapes

1. ✅ **Testez en mode sandbox** (configuration actuelle)
2. ⏳ **Attendez la validation** de votre compte FedaPay
3. 🔄 **Passez en mode live** quand votre compte sera validé
4. 🚀 **Déployez en production** avec HTTPS

## Support

- Email FedaPay: support@fedapay.com
- Documentation: https://docs.fedapay.com
- Dashboard Sandbox: https://sandbox.fedapay.com
- Dashboard Live: https://fedapay.com
