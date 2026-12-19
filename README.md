# Candy Crush Clone (KorGE 3.4.0)

Implémentation en Kotlin Multiplateforme avec le moteur de jeu **KorGE 3.4.0** d'un jeu de type « match 3 » conforme au cahier des charges (`docs/Cahier-des-charges-candy-crush-clone.md`).

## Lancer le jeu et les tests

Prérequis : JDK 17 (le wrapper Gradle 7.5 est fourni dans le dépôt).

- **Lancer les tests unitaires (JVM)** :
  ```bash
  ./gradlew jvmTest
  ```
- **Lancer le jeu sur PC (JVM)** :
  ```bash
  ./gradlew runJvm
  ```

### Commandes en jeu

- **Souris / Écran tactile** : appuyer sur un bonbon et le faire glisser vers une case voisine (haut, bas, gauche ou droite).
- **Menu de réglages** (roue dentée en haut à droite) :
  - Activer / couper les effets sonores (activés par défaut)
  - Activer / couper la musique en boucle (coupée par défaut)
  - Mélanger (nouvelle grille aléatoire sans alignement)
  - Recommencer (recharge le niveau d'origine et la réserve)
- **Touches de débogage** (optionnelles) :
  - `P` : affiche la grille actuelle en notation texte dans la console
  - `D` : bascule entre les sprites de bonbons et les lettres de débogage (`A`–`E`)
  - `S` : mélange la grille
  - `R` : recommence le niveau

## Organisation du code

Le code source se trouve dans `src/commonMain/kotlin/j4k/candycrush/` et est séparé en deux couches indépendantes : **logique** (sans aucune dépendance d'affichage, de son ou d'entrée KorGE, hormis `com.soywiz.korma.geom.Point`) et **présentation**.

### Logique du jeu (testable sans fenêtre)

- **`j4k.candycrush.model`** :
  - `Tile` : énumération des types de cases (`A` à `E`, `Wall`, `Hole`, `OutOfSpace`) et utilitaires (`shortName`, `getTile`, `randomTile`).
  - `TileCell` : association entre un `Tile` et sa position `PositionGrid.Position`.
  - `Row` : ligne modifiable de la grille, avec gestion de la ligne sentinelle `Row.outOfSpace()`.
  - `GameField` : grille `columnsSize × rowSize` avec lecture/écriture sécurisée hors grille, clonage et sérialisation en notation texte (`fromString`, `toString`).
  - `Level` : définition d'un niveau (grille, réserve optionnelle consommée de bas en haut par colonne puis tirage aléatoire, nombre maximal de coups, objectifs `TileObjective`).
  - `StandardLevel` : données figées du niveau officiel (grille 5×9, réserve 5×2, 42 coups, objectifs 18 `A` et 22 `C`).
- **`j4k.candycrush.math`** :
  - `PositionGrid` : conversion bidirectionnelle entre indices de cases (`Position`) et coordonnées pixels (`Point`).
- **`j4k.candycrush`** :
  - `GameMechanics` : opérations élémentaires sur un `GameField` (échange, validation d'échange, détection d'alignements horizontaux/verticaux/croisés, suppression, gravité `dropToGround`/`dropAllToGround`, calcul et application des insertions `getNewTileMoves`/`insert`).
  - `GameEngine` : orchestration complète d'une partie testable sans affichage (enchaînement des vagues et réactions en chaîne, score `20 × bonbons × multiplicateur`, multiplicateur ×2 sur alignements multiples au premier coup puis +1 par vague suivante, décompte des coups et objectifs, détection victoire/défaite, `restart`, `shuffle`).

### Présentation KorGE (`j4k.candycrush` et `j4k.candycrush.view`)

- `Main` (`CandyCrushModule`) : point d'entrée `main` et configuration KorGE (fenêtre 540×960, résolution virtuelle 810×1440, titre « Candy Crush »).
- `CandyResources` : chargement des textures, découpage des planches de sprites (`candy_donuts.png`, `test_fruits.png`), polices bitmap (`candy.fnt`, `candy-small.fnt`), nine-patchs, sons et musiques.
- `AudioController` : gestion des effets sonores (suppression, erreur, combos ×2 à ×6+) avec coupure immédiate, et lecture séquentielle en boucle des deux morceaux de musique sans blocage du thread principal.
- `SettingsMenuView` : bouton roue dentée et colonne des 4 boutons de réglages avec états visuels (normal, survol, clic, actif/inactif).
- `EndGameDialogView` : fenêtre modale « Bravo ! » / « Perdu ! » avec les boutons « Rejouer » et « Nouvelle grille ».
- `CandyScene` : scène unique assemblant le fond, le HUD, la grille de jeu, la capture des gestes souris/tactiles et l'animation parallèle des vagues (échange, suppression, chute, arrivée par le haut, textes flottants `+points` et `xN`).

### Tests unitaires (`src/commonTest/kotlin/j4k/candycrush/`)

- `model.ModelTest` : `Tile`, `Row`, `GameField` (notation texte, accès hors grille, clonage), `Level` (réserve et source déterministe) et `StandardLevel`.
- `math.PositionGridTest` : conversions pixels/cases et bornes de grille.
- `GameMechanicsTest` : échanges, validité, alignements (3, 6, croisement L/T, trous), chute et ordre de remplissage.
- `GameEngineTest` : score, multiplicateur (alignement multiple et réactions en chaîne), victoire au dernier coup, défaite lorsque les coups atteignent 0, mélange sans alignement et redémarrage.

## Choix effectués là où le cahier des charges laisse la liberté

- **Architecture du déroulement de partie** : ajout de la classe `GameEngine` dans la couche logique pour isoler le calcul du score, des multiplicateurs, des réactions en chaîne, du mélange, du redémarrage et des conditions de fin de niveau (exigence EQ-06). `CandyScene` consomme les résultats de chaque vague (`beginMove` puis `resolveNextChainWave`) pour les animer de façon synchronisée.
- **Durées d'animation** : échange en 0,16 s (aller-retour en 0,32 s), suppression en 0,20 s, chute et insertion simultanées à raison de 0,30 s par ligne parcourue (soit environ 2,7 s pour une colonne complète de 9 cases, respectant l'ordre de grandeur de EF-11 et le plafond de 6 s de CA-23).
- **Insertion en cascade** : les nouveaux bonbons apparaissent juste au-dessus du bord supérieur de la grille dans un conteneur masqué (`clipContainer`), espacés d'une case par colonne, et tombent en même temps que les bonbons déjà présents avec un fondu d'apparition de 0,25 s.
- **Gestion des textes des boutons de fin de niveau** : `candy-small.fnt` étant teintée orange, un `ColorMatrixFilter` blanc lui est appliqué sur les boutons roses afin d'obtenir un contraste net comme sur les maquettes.
- **Réserve lors d'un mélange (`Mélanger` / `Nouvelle grille`)** : le mélange remplace la grille en place sans alignement et remet à zéro score, coups et objectifs, tandis que `Recommencer` / `Rejouer` recharge intégralement la grille et la réserve d'origine.

## Écarts éventuels par rapport au cahier des charges

- Aucun écart fonctionnel connu sur la cible JVM (aucune dépendance externe ajoutée et versions de KorGE 3.4.0, Kotlin 1.6.21 et Gradle 7.5 conservées à l'identique).
- La gestion tactile (EF-38) s'appuie sur le système unifié de pointeur KorGE (événements `mouse` déclenchés également par le toucher) ; elle n'a pas été testée physiquement sur un écran tactile matériel lors de la validation sur PC.
