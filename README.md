# Candy Crush Clone (KorGE 3.4.0)

Jeu de type « match 3 » réalisé en Kotlin multiplateforme avec le moteur KorGE 3.4.0, conformément au cahier des charges (`docs/Cahier-des-charges-candy-crush-clone.md`).

## Prérequis et commandes

- **JDK 17** et **Gradle 7.5** (wrapper fourni, configuration Gradle inchangée).
- Lancer le jeu sur PC (cible JVM) :
  ```bash
  ./gradlew runJvm
  ```
  (Sous Windows PowerShell : `.\gradlew.bat runJvm`)
- Lancer les tests unitaires :
  ```bash
  ./gradlew jvmTest
  ```
  (Sous Windows PowerShell : `.\gradlew.bat jvmTest`)

## Organisation du code

Tout le code source se trouve sous `src/commonMain/kotlin/j4k/candycrush/` et les tests sous `src/commonTest/kotlin/j4k/candycrush/`.

### Logique du jeu (sans dépendance d'affichage, d'audio ou d'entrée KorGE)
- `j4k.candycrush.math` :
  - `PositionGrid` (et `PositionGrid.Position`) : conversion entre coordonnées en cases `(column, row)` et pixels à l'écran, avec `com.soywiz.korma.geom.Point`.
- `j4k.candycrush.model` :
  - `Tile` : énumération des types de cases (`A`–`E`, `Wall`, `Hole`, `OutOfSpace`) et conversions associées.
  - `TileCell` : association entre un `Tile` et sa `PositionGrid.Position`.
  - `Row` : ligne modifiable de la grille, avec ligne sentinelle `Row.outOfSpace()`.
  - `GameField` : grille 2D, lecture/écriture, accès hors grille, clonage et notation texte (`toString` / `fromString`).
  - `Level` : définition du niveau (grille, réserve, 42 coups, objectifs `A = 18` et `C = 22`), tirage dans la réserve (`getNextTile`) et réinitialisation (`reset`).
- `j4k.candycrush` :
  - `GameMechanics` : opérations sur la grille (échange, validation d'échange, alignements horizontaux/verticaux/croisements, suppression, chute, insertions de bas en haut via `Move` et `InsertMove`).
  - `GameSession` et `GameStatus` : suivi complet d'une partie (coups restants, score avec multiplicateur ×1/×2 puis +1 par vague de réaction en chaîne, objectifs, détection de victoire/défaite, `restart` et `shuffle`).

### Présentation, audio et point d'entrée
- `j4k.candycrush` :
  - `Main.kt` : point d'entrée KorGE (`540 × 960` sur PC, résolution virtuelle `810 × 1440`, titre « Candy Crush »).
- `j4k.candycrush.audio` :
  - `AudioManager` : lecture et coupure immédiate des effets sonores (`clear`, `wrong_move`, `drop_ground`, `multi_2` à `multi_6`) ainsi que lecture en boucle séquentielle et non bloquante des pistes musicales (`readMusic()`).
- `j4k.candycrush.view` :
  - `GameResources` : chargement des planches de bonbons (`candy_donuts.png`, `test_fruits.png`), boutons de réglages, neuf-patchs (`message_box.9.png`, `button.9.png`) et polices bitmap (`candy.fnt`, `candy-small.fnt`).
  - `GameView` : affichage de la grille et du bandeau supérieur, gestion des gestes souris/tactile, verrouillage pendant les animations, animations simultanées par vague, points flottants, bannière de multiplicateur et touches de débogage (`P`, `D`, `S`, `R`).
  - `SettingsMenu` : roue dentée et menu déroulant à 4 boutons (sons, musique, mélanger, recommencer) avec états normal/survol/clic/actif.
  - `EndDialog` : fenêtre modale centrée « Bravo ! » / « Perdu ! » avec boutons « Rejouer » et « Nouvelle grille ».

## Choix de conception et précisions

- **Séparation logique / présentation** : le calcul des points, du multiplicateur, des réactions en chaîne, de la fin de partie (`GameSession`), du recommencement (`restart`) et du mélange sans alignement initial (`shuffle`) est regroupé dans la couche logique sans dépendance KorGE, ce qui permet un test complet via `./gradlew jvmTest`.
- **Tests déterministes** : `Level` et `GameSession.shuffle` acceptent un fournisseur de bonbons injectable (`randomTileProvider`) afin qu'aucun test ne dépende du hasard.
- **Coordonnées dans `PositionGrid.getField`** : utilisation d'une division entière arrondie vers $-\infty$ (`floorDiv`) pour les coordonnées relatives au coin de la grille afin que les pixels situés juste à gauche ou au-dessus de la grille (`posX < x` ou `posY < y`) soient bien considérés hors grille (`-1`).
- **Rythme et fluidité des animations** : tous les bonbons qui tombent ou apparaissent lors d'une même vague sont animés en parallèle à `0,25 s` par ligne parcourue (environ `2,25 s` pour remplir une colonne complète de 9 cases, en dessous du seuil de `6 s` de CA-23). Le son fourni `sounds/drop_ground.mp3` est joué à la fin de la chute des bonbons.
- **Musique non bloquante** : les morceaux MP3 sont chargés en flux continu via `readMusic()` au démarrage et joués dans une coroutine dédiée afin d'éviter tout gel lors de l'activation ou de la coupure.

## Écarts ou limites connus

- **Écran tactile (CA-18)** : la prise en charge tactile repose sur la conversion native des événements tactiles vers les événements pointeur (`mouse`) dans KorGE, mais n'a pas été testée physiquement sur un écran tactile dans cet environnement PC.
- **Avertissements Gradle préexistants** : le plugin KorGE 3.4.0 émet sous Gradle 7.5 un avertissement de dépendance implicite sur `korgeProcessedResourcesJvmMain` sans empêcher la compilation ni l'exécution (`BUILD SUCCESSFUL`).
