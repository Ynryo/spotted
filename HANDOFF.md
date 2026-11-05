# Handoff - Spotted Android

## 1. Objectif global & Contexte
Refactorisation de la couche API et du modèle de données des marqueurs (`MarkerStandardized`) pour migrer définitivement de l'ancienne API BusTracker vers la nouvelle API Spotted standardisée.

- **Branche courante** : `refactor/marker-standardized-spotted-api`
- **Branche cible** : `develop`

---

## 2. Travail accompli
Découpage et validation de commits conventionnels et atomiques :
1. `build(gradle): configure build caching and disable vfs watch` (`16d41f6`)
   - Optimisation de la vitesse de build Gradle en local/NAS.
2. `refactor(api): remove legacy bus-tracker service and add networks/regions endpoints` (`66c709e`)
   - Suppression définitive de `BusTrackerFetcher.java` et `BusTrackerApiService.java`.
   - Ajout des routes `networks` et `regions` dans `SpottedApiService.java` et `SpottedFetcher.java`.
3. `refactor(models): flatten MarkerStandardized and update spotted api pojos` (`a20e2bf`)
   - Aplatissement de `MarkerStandardized` (suppression de `MarkerIdentity`, `MarkerPosition`, `MarkerStyle`, `MarkerTrip`, `MarkerVehicle`).
   - Ajout de `SpottedLineDetails`, `SpottedVehicleData` et des enums (`StopPositionType`, etc.).
4. `fix(filters): default network visibility to true and harden null checks` (`9c820ca`)
   - Prévention des `NullPointerException` dans `LateralDrawerActivity` sur les réseaux non renseignés.
   - Visibilité par défaut des réseaux activée.
5. `feat(ui): add gps position type badge and use line number for marker cache key` (`cf3b783`)
   - Badge visuel du mode de position GPS (`gps_position_type_badge.xml` + drawables associés).
   - Utilisation de `lineNumber` pour la clé de cache bitmap dans `MarkerArtist`.

---

## 3. Prochaines étapes immédiates
1. Compiler et valider les tests unitaires / instrumentation :
   ```powershell
   ./gradlew assembleDebug
   ```
2. Tester le comportement sur émulateur ou appareil physique (affichage des marqueurs, rafraîchissement temps réel, drawer de filtre).
3. Ouvrir la Pull Request vers `develop` une fois les tests validés.

---

## 4. Points de vigilance / Commandes utiles
- **Commandes utiles** :
  ```powershell
  # Vérification compilation
  ./gradlew assembleDebug

  # Statut Git
  git status
  git log -n 5 --oneline
  ```
