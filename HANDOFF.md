# Handoff - Spotted Android

## 1. Objectif global & Contexte

Refonte et dynamisation du badge de tracking / télémétrie des véhicules (`little_badge.xml` et
`JourneyTrackingType`) dans la fiche détaillée du véhicule (`MarkerStopsDetailActivity`).
Affichage dynamique selon le type de positionnement : GPS (vert, satellite), Calculé (orange,
réticule de visée), Théorique (rouge, horloge analogique).

- **Branche courante** : `feature/journey-tracking-badge`
- **Branche cible** : `develop`
- **Précédent jalon** : `refactor/marker-standardized-spotted-api` mergé avec succès dans `develop`.
- **todoMatic** : Projet ID 9 (Catégorie `code_perso`)

---

## 2. Travail accompli

- **Fusion Git Flow** :
    - `refactor/marker-standardized-spotted-api` a été mergé dans `develop` sans conflit via
      `--no-ff`.
    - Création de la nouvelle branche de fonctionnalité `feature/journey-tracking-badge` depuis
      `develop`.
- **Nouveau modèle `JourneyTrackingType`** :
    - Remplacement de l'ancien `StopPositionType` par `JourneyTrackingType`.
    - Enum auto-portant contenant libellé (`getLabel()`), couleur dynamique (`getColor()`), et
      ressource d'icône (`getIconRessouce()`).
    - Support de `GPS` (`#2EA235`, `icon_satellite`), `COMPUTED` (`#FC9403`, `icon_track_changes`),
      `THEORETICAL` (`#D10E00`, `icon_nest_clock_farsight_analog`) et repli `UNKNOWN`.
    - Tolérance aux variations JSON du backend avec
      `@SerializedName(value = "THEORETICAL", alternate = {"THEORICAL"})`.
    - Mise à jour de `SpottedMarkerPosition` et `MarkerStandardized`.
- **Layout & Assets (`little_badge.xml`)** :
    - Remplacement de `gps_position_type_badge.xml` par le layout modulaire `little_badge.xml`.
    - Ajout des identifiants `badgeIcon` (`ImageView`) et `badgeText` (`TextView`).
    - Importation des vecteurs Material Icons `icon_track_changes.xml` et
      `icon_nest_clock_farsight_analog.xml`.
    - Inclusion de `little_badge` dans l'en-tête `tvLigneRow` de `vehicle_details.xml`.
- **Logique dynamique dans `MarkerStopsDetailActivity.java`** :
    - Implémentation sécurisée de `setupTrackingTypeBadge(view, markerStandardized)` :
        - Tolérance aux pannes : masqué (`GONE`) si `trackingType == null`.
        - Tinting dynamique de la pastille d'icône avec la couleur d'état.
        - Injection du titre (`badgeText`) et de la description explicative (`badgeDescription`).
- **Itération UI - Carte de Télémétrie en pied de page (Proposition 3)** :
    - Déplacement de `little_badge` sous le `RecyclerView` (`rvStops`) dans `vehicle_details.xml`.
    - Refonte de `little_badge.xml` en carte d'information horizontale (`bg_tracking_card.xml`).
    - Enrichissement de `JourneyTrackingType.java` avec `getDescription()` pour chaque mode de suivi.
        - Tolérance aux pannes : masqué (`GONE`) si `trackingType == null`.
        - Tinting propre du background avec `.mutate().setTint(...)`.
        - Mise à jour du texte (`tvBadge.setText(...)`) et de l'icône
          (`ivBadge.setImageResource(...)`).
        - Appels à l'ouverture initiale de l'en-tête et lors de la réception des détails complets.

---

## 3. Prochaines étapes immédiates

1. **Validation visuelle sur émulateur ou device** :
    - Vérifier l'affichage du badge pour les différents types de véhicules (GPS, Calculé,
      Théorique).
    - Vérifier le repli propre lorsque la position n'a pas de télémétrie.
2. **Commit & Push** :
    - Committer l'ensemble des fichiers sur `feature/journey-tracking-badge`.
    - `git push origin feature/journey-tracking-badge`.

---

## 4. Points de vigilance / Commandes utiles
- **Commandes utiles** :
  ```powershell
  # Compilation debug
  $env:JAVA_HOME = "$env:LOCALAPPDATA\Programs\Android Studio\jbr"
  ./gradlew compileDebugJavaWithJavac --no-daemon

  # Tests unitaires
  ./gradlew testDebugUnitTest --no-daemon

  # Statut Git
  git status
  ```
