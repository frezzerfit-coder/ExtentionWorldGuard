# ClaimsShop — squelette de plugin (Paper 26.2)

Système de claims à tailles fixes, achat unique via Vault, GUI complète,
protection déléguée à WorldGuard.

## Compilation

Prérequis : Java 21+, Maven, accès internet (dépôts PaperMC / EngineHub / JitPack).

```bash
mvn clean package
```

Le jar compilé se trouve dans `target/claims-plugin.jar`. Copie-le dans le
dossier `plugins/` de ton serveur, avec WorldGuard, WorldEdit et Vault
(+ un plugin d'économie compatible Vault comme EssentialsX, que tu as déjà).

## Où sont réglées les tailles et prix ?

Dans `src/main/resources/config.yml` (copié dans `plugins/ClaimsShop/config.yml`
au premier lancement) :

```yaml
sizes:
  small:
    display-name: "Petit (25x25)"
    dimension: 25
    price: 500
  ...
```

Modifie librement les tailles, noms d'affichage et prix. `refund-on-delete`
contrôle si la suppression rembourse (désactivé par défaut, comme demandé).

## Ce qui est couvert par ce squelette

| Exigence du cahier des charges | Statut |
|---|---|
| Tailles multiples à prix fixes | ✅ config.yml |
| Paiement unique, pas de loyer | ✅ EconomyManager.withdraw() une seule fois |
| GUI (liste, infos, achat, suppression) | ✅ MenuFactory + GUIListener |
| Téléportation depuis le GUI | ✅ |
| Nom personnalisé + renommage | ✅ via chat après clic |
| Fusion de claims adjacents (même joueur) | ✅ rectangles parfaitement alignés |
| Suppression sans remboursement par défaut | ✅ |
| Protection contre les autres joueurs | ✅ région WorldGuard + flags configurables |
| Autoriser certains joueurs sur son claim | ✅ `ClaimManager#trustPlayer/untrustPlayer` (à relier à un bouton GUI, pas encore fait) |

## Limites connues / à compléter toi-même

1. **Fusion** : ne fonctionne que si les deux claims ont exactement la même
   largeur/hauteur sur l'axe partagé (ex: deux 25×25 côte à côte → 25×50).
   Un "L" ou des tailles différentes ne sont pas fusionnables tels quels —
   c'est une contrainte géométrique normale pour garder une seule région
   rectangulaire.
2. **Trust/membres** : la logique existe côté `ClaimManager`, mais il manque
   le bouton GUI + la sélection du joueur à ajouter (liste des joueurs en
   ligne, par ex.). Facile à ajouter en t'inspirant de `buildMergeSelect`.
3. **Stockage** : YAML simple (`claims.yml`). Largement suffisant pour un
   serveur moyen ; si tu as des milliers de claims, migre vers SQLite en
   gardant la même interface `ClaimStorage`.
4. **Un seul plugin d'économie** : testé conceptuellement avec Vault +
   EssentialsX (que tu as déjà dans ta liste de plugins).
5. Pas de commande admin dédiée (`/claims admin ...`) pour gérer les claims
   d'autrui — la permission `claims.admin` est déclarée dans `plugin.yml`
   mais pas encore branchée à une action.

## Prochaines étapes suggérées

- Ajouter un bouton "Membres" dans `buildClaimDetail` relié à `trustPlayer`.
- Ajouter une commande `/claims admin delete <joueur> <claim>` pour le staff.
- Remplacer le YAML par SQLite si le nombre de claims devient important.
- Ajouter des sons/effets de particules à la téléportation et à l'achat.
