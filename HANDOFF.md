# Handoff - Spotted Android

## 1. Objectif global & Contexte

Refonte de la section d'informations du trajet (`Position`, `Affluence`, `PMR`, `Vélos`) dans la
fiche détaillée du véhicule (`MarkerStopsDetailActivity`) avec pastilles tonales, titre de catégorie
au-dessus et valeur en dessous.

- **Branche courante** : `feature/journey-tracking-badge`
- **Branche cible** : `develop`
- **Précédent jalon** : `refactor/marker-standardized-spotted-api` mergé dans `develop` ; commits
  récents `9d2c900`, `08850bd`, `01ca7de` sur `feature/journey-tracking-badge`.
- **todoMatic** : Projet ID 9 (Catégorie `code_perso`)

---

## 2. Travail accompli

- **Icônes vectorielles générées** :
    - `ic_bike_not_accessible.xml` (vélo barré avec découpe Material Symbols).
    - `ic_medium_occupancy.xml` (2 silhouettes) et `ic_high_occupancy.xml` (3 silhouettes) à partir
      de `ic_low_occupancy.xml` avec superposition nette.
- **Modèles & données** :
    - `JourneyOccupancy.java` : libellés (`Faible`, `Modérée`, `Élevée`, `Non défini`) et couleurs
      (`#2EA235`, `#FC9403`, `#D10E00`, `#595959`).
    - `JourneyAccessibilityFlags.java` : ajout de `getShortLabel(Target)` (`PMR` / `Vélos`) et
      `getShortStatusLabel()` (`Oui` / `Non`).
    - `MarkerStandardized.java` : propagation de `occupancy`, `wheelchairAccessibility` et
      `bikeAccessibility` depuis `SpottedJourneyDetails`.
- **UI & Logique (`icon_pill_badge.xml`, `vehicle_details.xml`,
  `MarkerStopsDetailActivity.java`)** :
    - Section `"Informations du trajet"` (`journeyInfoSection`) alignée à gauche sous `rvStops`.
    - Pastilles `38dp × 38dp` (fond tonal `alpha=34`, bordure `1dp` `alpha=72`, coins `10dp`) avec
      mot-clé au-dessus (`Position`, `Affluence`, `PMR`, `Vélos`) et valeur en dessous (`GPS`/
      `Calculé`/`Théorique`, `Faible`/`Modérée`/`Élevée`, `Oui`/`Non`).
    - Masquage automatique (`View.GONE`) des valeurs `null` ou `UNKNOWN`, et de la section entière
      si aucune info n'est disponible.
    - Compilation vérifiée :
      `./gradlew compileDebugJavaWithJavac --no-daemon --no-configuration-cache --no-build-cache` →
      `BUILD SUCCESSFUL`.

---

## 3. Prochaines étapes immédiates

1. **Validation visuelle sur émulateur ou device** :
    - Vérifier le rendu de la section `"Informations du trajet"` (alignement à gauche, lisibilité
      des titres et valeurs, masquage des `UNKNOWN`).
2. **Nettoyage & Commit Git Flow** :
    - Vérifier si `little_badge.xml` et `bg_gps_badge.xml` sont encore utiles ou peuvent être
      supprimés.
    - Commiter les modifications sur `feature/journey-tracking-badge` (ex:
      `feat(journey): add journey info pills section in vehicle details`).
    - Merger `feature/journey-tracking-badge` dans `develop` (`--no-ff`) puis pousser.

---

## 4. Points de vigilance / Commandes utiles

- **Commandes utiles** :
  ```powershell
  # Compilation debug (sans cache en cas de modif XML)
  $env:JAVA_HOME = "$env:LOCALAPPDATA\Programs\Android Studio\jbr"
  ./gradlew compileDebugJavaWithJavac --no-daemon --no-configuration-cache --no-build-cache

  # Tests unitaires
  ./gradlew testDebugUnitTest --no-daemon

  # Statut Git
  git status -sb
  ```
