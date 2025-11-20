# Guide de débogage - Images/Documents non affichés

## Problème

Les documents (images) n'apparaissent ni chez le client ni chez l'agent.

## Modifications apportées

### 1. Prévisualisation dans le formulaire

**Fichier modifié :** `pret-update.vue`

- Ajout de prévisualisations des images après upload
- Bouton pour supprimer une image avant sauvegarde
- Cela permet de vérifier si l'image est correctement chargée en base64

### 2. Gestion d'erreurs d'affichage

**Fichiers modifiés :**

- `pret-details.component.ts` (vue agent)
- `pret-details-client.vue` (vue client)

Ajout de la fonction `handleImageError` qui :

- Log l'erreur dans la console
- Remplace l'image par un placeholder "Image non disponible"
- Affiche une alerte à l'utilisateur

## Comment tester

### Étape 1 : Vérifier l'upload

1. Créez une nouvelle demande de prêt (ou modifiez une existante)
2. Uploadez une image pour "Pièce d'identité"
3. **Vérifiez que la prévisualisation s'affiche immédiatement** sous le champ
4. Si la prévisualisation s'affiche, l'image est bien convertie en base64

### Étape 2 : Vérifier la sauvegarde

1. Sauvegardez le prêt
2. Ouvrez la console du navigateur (F12)
3. Allez dans l'onglet "Réseau" / "Network"
4. Regardez la requête POST ou PUT vers `/api/prets` ou `/api/client/pret`
5. Dans le payload (données envoyées), vérifiez que le champ `pieceIdentite` contient une longue chaîne commençant par `data:image/...`

### Étape 3 : Vérifier la récupération

1. Affichez les détails du prêt (agent ou client)
2. Ouvrez la console du navigateur (F12)
3. Regardez la requête GET vers `/api/prets/{id}`
4. Dans la réponse, vérifiez que le champ `pieceIdentite` contient la chaîne `data:image/...`
5. Si la chaîne est là mais l'image ne s'affiche pas, vous verrez dans la console :
   ```
   Erreur de chargement de l'image: data:image/...
   ```

## Causes possibles du problème

### 1. Les images ne sont pas sauvegardées

**Symptôme :** La prévisualisation fonctionne mais après sauvegarde, le champ est vide

**Cause probable :**

- Le champ en base de données n'est pas assez grand pour stocker le base64
- Problème de validation côté backend

**Solution :**
Vérifiez dans `Pret.java` que les colonnes sont définies avec `length = 500` ou plus:

```java
@Column(name = "piece_identite", length = 500)
private String pieceIdentite;

```

Pour les images en base64, il faudrait augmenter à `columnDefinition = "TEXT"`:

```java
@Column(name = "piece_identite", columnDefinition = "TEXT")
private String pieceIdentite;

```

### 2. Les images ne sont pas récupérées

**Symptôme :** Les données sont en base mais ne s'affichent pas

**Cause probable :**

- Le DTO ne mappe pas correctement les champs
- Le service ne retourne pas tous les champs

**Solution :**
Vérifiez dans `PretDTO.java` que tous les champs d'images sont présents.

### 3. Format base64 incorrect

**Symptôme :** L'image est sauvegardée mais ne s'affiche pas (erreur dans console)

**Cause probable :**

- Le format base64 n'inclut pas le préfixe `data:image/...`

**Vérification :**
Dans la console, la chaîne doit commencer par:

```
data:image/jpeg;base64,/9j/4AAQSkZJRg...
```

ou

```
data:image/png;base64,iVBORw0KGgoAAAANS...
```

### 4. Limite de taille de requête HTTP

**Symptôme :** Les petites images fonctionnent mais pas les grandes

**Cause probable :**

- Limite de taille de requête HTTP dépassée

**Solution :**
Dans `application.yml` ou `application.properties`, augmentez:

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

## Actions recommandées

1. **Compilez et redémarrez l'application**

   ```bash
   mvn clean install
   ./mvnw (sous Windows)
   ```

2. **Testez avec une petite image** (< 100KB)

   - Si ça fonctionne, c'est un problème de taille
   - Si ça ne fonctionne pas, c'est un problème de format/sauvegarde

3. **Vérifiez la console navigateur**

   - Logs de l'upload
   - Logs de récupération
   - Messages d'erreur

4. **Vérifiez les logs serveur**
   - Erreurs de validation
   - Erreurs de base de données
   - Dépassement de limite

## Contact

Si le problème persiste après ces vérifications, fournissez :

1. Les logs de la console navigateur (F12)
2. Les logs du serveur
3. Un exemple de payload de la requête POST/PUT
4. La taille approximative de l'image uploadée
