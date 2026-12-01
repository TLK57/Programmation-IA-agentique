# Candy Crush Clone (KorGE 3.4.0 / Kotlin Multiplatform)

Implémentation du jeu **Candy Crush Clone** conforme au cahier des charges v1.0 (sections 4 à 8).

## 1. Lancement et tests

Placez les ressources fournies (images, polices, sons, musiques) dans `src/commonMain/resources/`, puis exécutez depuis la racine du projet (avec JDK 17 et Gradle 7.5) :

- **Lancer le jeu sur PC (JVM)** :
  ```bash
  ./gradlew runJvm
  ```
- **Exécuter les tests unitaires** :
  ```bash
  ./gradlew jvmTest
  ```

## 2. Organisation du code

- **`j4k.candycrush.model`** (logique pure sans affichage) :
  - `Tile` : énumération ordonnée (`A`, `B`, `C`, `D`, `E`, `Wall`, `Hole`, `OutOfSpace`) et conversions.
  - `TileCell` : paire `(tile, position)`.
  - `Row` : ligne modifiable avec sentinelle `Row.outOfSpace()`.
  - `GameField` : grille `columnsSize × rowSize`, clonage et sérialisation texte (`toString` / `fromString`).
  - `Level` : niveau officiel `5 × 9`, réserve `5 × 2` consommée du bas vers le haut (`getNextTile`), 42 coups et objectifs (`A = 18`, `C = 22`).
- **`j4k.candycrush.math`** :
  - `PositionGrid` et `PositionGrid.Position` : conversion cases ↔ pixels (`Point` de `com.soywiz.korma.geom`).
- **`j4k.candycrush`** :
  - `GameMechanics` : échange, `isSwapAllowed`, alignements horizontaux/verticaux de longueur quelconque, chute (`dropToGround`, `dropAllToGround`) et insertions ordonnées de bas en haut (`getNewTileMoves`, `insert`).
  - `GameSession` : moteur de partie sans affichage (score `20 × bonbons × multiplicateur`, réactions en chaîne, objectifs, victoire prioritaire sur la défaite, recommencer et mélanger sans alignement).
- **`j4k.candycrush.view`** :
  - `CandyCrushScene` et `CandyCrushModule` (`main.kt`) : scène KorGE 3.4.0 en résolution virtuelle `810 × 1440` (fenêtre `540 × 960`), animations d'échange/suppression/chute, HUD, tiroir de réglages, modale `Bravo !` / `Perdu !` et touches de débogage (`P`, `D`, `S`, `R`).
