# Candy Crush Clone (match 3) — KorGE 3.4.0

Jeu de type « match 3 » réalisé en Kotlin avec le moteur KorGE 3.4.0, selon le cahier des charges
`docs/Cahier-des-charges-candy-crush-clone.md` (version 2.0).

## Lancer le jeu et les tests

Prérequis : JDK 17. Le wrapper Gradle 7.5 est fourni.

```bash
./gradlew runJvm     # lance le jeu (fenêtre portrait 540 × 960, titre « Candy Crush »)
./gradlew jvmTest    # lance les tests unitaires
```

Sous Windows : `gradlew.bat runJvm` et `gradlew.bat jvmTest`.

### Commandes

- **Jouer** : appuyer sur un bonbon et le faire glisser vers une case voisine (souris ou toucher).
- **Roue dentée** (en haut à droite) : ouvre / ferme le menu : sons, musique, mélanger, recommencer.
- **Touches de débogage** : `P` affiche la grille en notation texte dans la console, `D` affiche les
  bonbons sous forme de lettres A–E, `S` mélange, `R` recommence.

## Organisation du code

Tout le code est sous `src/commonMain/kotlin/j4k/candycrush`. La logique (paquets `model`, `math`,
`game`, `input` et la classe `GameMechanics`) n'importe aucune classe d'affichage, d'audio ou de saisie
de KorGE : seule la classe `Point` de `com.soywiz.korma.geom` est utilisée par `PositionGrid`.
La présentation (`view`, `audio`, `Main.kt`) dépend de la logique, jamais l'inverse.

| Paquet / fichier | Rôle |
|---|---|
| `model.Tile` | Contenu d'une case : bonbons `A`–`E`, `Wall`, `Hole`, `OutOfSpace` ; lettres de la notation texte. |
| `model.Row`, `model.GameField` | Ligne et grille ; lecture/écriture de la notation texte (`[A, B, H]`), accès hors grille, copie. |
| `model.TileCell` | Un bonbon et sa position. |
| `model.Level`, `model.DefaultLevel` | Niveau : grille, réserve (EF-23), nombre de coups, objectifs. `DefaultLevel` contient les données de la section 4.6. |
| `math.PositionGrid` | Correspondance cases ↔ pixels. |
| `GameMechanics` | Interface imposée : échange, validité, alignements, chute, remplissage. |
| `game.GameSession` | Une partie : joue un coup complet (échange, vagues, réactions en chaîne), score, coups, objectifs, victoire / défaite, rejouer, mélanger. |
| `game.ScoreRules` | Règles de points (20 points par bonbon × multiplicateur). |
| `game.TurnResult`, `game.Wave`, `game.GameStatus` | Description d'un coup joué, vague par vague, utilisée par l'affichage pour l'animer. |
| `input.SwipeDetector` | Transforme un geste (pixels) en échange de deux cases voisines (EF-01, EF-02). |
| `view.GameScreen` | Contrôleur de l'écran : relie la partie, l'affichage, l'audio et les gestes ; bloque les gestes pendant les animations. |
| `view.BoardView` | Sprites des bonbons et animations (échange, aller-retour, disparition, chute, arrivée, points gagnés). |
| `view.HudView` | Coups restants, objectifs, score, multiplicateur « x2 »… |
| `view.SettingsMenu`, `view.ImageButton` | Roue dentée et menu de 4 boutons avec états survol / clic. |
| `view.EndDialog` | Écran de fin « Bravo ! » / « Perdu ! » avec « Rejouer » et « Nouvelle grille ». |
| `view.Assets`, `view.Layout` | Chargement des ressources ; dimensions et positions à l'écran. |
| `audio.AudioManager` | Effets sonores (suppression, erreur, combos, chute) et musique en boucle. |
| `Main.kt` | Point d'entrée `j4k.candycrush.MainKt`. |

### Déroulement d'un coup

1. `SwipeDetector` reconnaît un échange entre deux cases voisines.
2. `GameScreen` appelle `GameSession.playMove(from, to)`, qui calcule **tout le coup d'un bloc** :
   validité, coup décompté, vagues successives (suppression → chute → remplissage) jusqu'à stabilité,
   points et multiplicateurs, compteurs d'objectifs, état de fin de niveau. Le résultat est un `TurnResult`.
3. `GameScreen` rejoue ce résultat à l'écran, vague après vague (`BoardView`, `HudView`, `AudioManager`).
   Les gestes sont ignorés tant que cette animation n'est pas finie ; « Rejouer » / « Mélanger » l'annulent
   et redessinent la grille à partir de l'état de la logique, ce qui garantit qu'aucun bonbon n'est dupliqué
   ou perdu.

### Tests (`src/commonTest/kotlin`)

Tests unitaires sans affichage et sans hasard (sources de bonbons déterministes injectées) :
`TileTest`, `RowTest`, `GameFieldTest` (notation texte, hors grille, copie, colonnes), `LevelTest` (réserve),
`PositionGridTest`, `GameMechanicsTest` (échange, validité, alignements de 3, 4, 6, horizontaux, verticaux,
croisements, trous, chute, remplissage et son ordre), `GameSessionTest` (score, multiplicateur, réactions
en chaîne, objectifs, victoire, `defeatWhenNoMovesLeftAndObjectivesNotReached`, rejouer, mélanger) et
`SwipeDetectorTest` (gestes).

## Choix faits là où le cahier des charges laisse la liberté

- **Paramètres libres de `Level`** : `Level(levelData, reserveData = null, maxMoves = 42,
  objectives = [A × 18, C × 22], tileSupplier = hasard)`. `tileSupplier` permet d'injecter une source
  déterministe dans les tests (EQ-05). `TileObjective` est la classe imbriquée `Level.TileObjective` ; un
  alias `j4k.candycrush.model.TileObjective` permet aussi de l'utiliser sans préfixe. `reserve` est de type
  `GameField?`.
- **`isSwapAllowed`** vérifie aussi que les deux cases sont voisines (un échange en diagonale ou à distance
  est refusé), en plus de la règle EF-03.
- **Écritures hors grille** (`Row.set`, `GameField.set`) : ignorées silencieusement (seules les lectures sont
  précisées par le cahier des charges).
- **`getField`** utilise une division entière arrondie vers le bas, pour qu'un pixel situé juste à gauche ou
  au-dessus de la grille donne une case hors grille (et non la case 0).
- **Ordre** : `listEmptyCells` renvoie les trous ligne par ligne, de haut en bas puis de gauche à droite ;
  à ligne égale, les `InsertMove` sont rangés de gauche à droite.
- **Multiplicateur de la première vague** : on compte les alignements distincts (horizontaux et verticaux)
  passant par les deux cases échangées ; à partir de deux, la vague vaut ×2.
- **Mélanger / Nouvelle grille** : recharge aussi la réserve d'origine, puis remplace toute la grille par des
  bonbons au hasard sans alignement (le tirage est refait tant que le bonbon s'aligne avec les deux voisins
  de gauche ou du dessus).
- **Animations** : échange 0,2 s, disparition 0,2 s, chute 0,3 s par ligne parcourue (une colonne entière
  de 9 cases se remplit en 2,7 s, sous la limite de 6 s de CA-23). Tous les bonbons d'une vague tombent en
  même temps ; les bonbons existants et les nouveaux (qui arrivent par le haut en fondu) tombent ensemble.
- **Sons** : à chaque vague, son de suppression ; en plus, son de combo quand le multiplicateur vaut au
  moins ×2 (`multi_2` à `multi_6`, puis `multi_6` au-delà) ; son de chute à la fin de chaque vague.
- **Points gagnés** : un texte par vague, affiché sur le bonbon du milieu de la liste des bonbons supprimés.
- **Disposition** : grille de cases de 121 px (5 × 9 cases dans le cadre blanc du fond), commençant à
  250 px du haut ; boutons du menu de 84 px.
- **Musique** : chargée en flux (`readMusic`) à la première activation pour ne pas figer le jeu ;
  les deux morceaux sont joués l'un après l'autre en boucle.

## Écarts par rapport au cahier des charges

- Aucune modification de la configuration Gradle, des versions de KorGE (3.4.0), Kotlin ou Gradle (7.5).
- Aucune dépendance externe ajoutée (ET-07).
- Le jeu au toucher (EF-38) repose sur l'émulation souris de KorGE pour les écrans tactiles ; il n'a pas
  pu être vérifié sur un écran tactile réel.
