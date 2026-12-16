# Candy Crush Clone (match 3) — Kotlin / KorGE 3.4.0

Jeu de type « match 3 » réalisé selon le cahier des charges `docs/Cahier-des-charges-candy-crush-clone.md` (version 2.0).
Le joueur échange deux bonbons voisins pour former des alignements d'au moins trois bonbons identiques, qui
disparaissent, rapportent des points et provoquent des réactions en chaîne. Il faut collecter 18 bonbons A et
22 bonbons C en 42 coups.

## Lancer le jeu et les tests

Prérequis : JDK 17 (le wrapper Gradle 7.5 est fourni).

```bash
./gradlew runJvm     # lance le jeu (fenêtre « Candy Crush », 540 × 960, portrait)
./gradlew jvmTest    # lance les tests unitaires
```

Sous Windows, utiliser `gradlew.bat` à la place de `./gradlew`.

### Commandes

- **Jouer** : appuyer sur un bonbon et le faire glisser vers une case voisine (souris ou toucher).
- **Réglages** : la roue dentée en haut à droite ouvre une colonne de 4 boutons : sons, musique, mélanger, recommencer.
- **Touches de débogage** (développeur) : `P` affiche la grille en notation texte dans la console,
  `D` remplace les bonbons par des lettres A à E, `S` mélange, `R` recommence.

## Organisation du code

Le code est séparé en deux parties : la **logique**, sans aucune dépendance à l'affichage de KorGE
(seule exception : le type `Point` utilisé par `PositionGrid`), et la **présentation**, qui dépend de la
logique et jamais l'inverse.

### Logique (testable sans fenêtre)

| Paquet / classe | Rôle |
|---|---|
| `j4k.candycrush.model.Tile` | Contenu d'une case : bonbons `A` à `E`, `Wall`, `Hole`, `OutOfSpace`. |
| `j4k.candycrush.model.TileCell` | Un contenu de case et sa position. |
| `j4k.candycrush.model.Row` | Une ligne de la grille (lecture hors ligne = `OutOfSpace`). |
| `j4k.candycrush.model.GameField` | La grille, sa notation texte (`toString` / `fromString`), copie. |
| `j4k.candycrush.model.Level` | Le niveau : grille, réserve, nombre de coups, objectifs ; `getNextTile` (réserve puis hasard). Contient les données du niveau de la section 4.6 (`Level.createDefault()`). |
| `j4k.candycrush.math.PositionGrid` | Correspondance entre cases et pixels. |
| `j4k.candycrush.GameMechanics` | Actions élémentaires sur la grille : échange, alignements, chute, remplissage (interface imposée de la section 7.2). |
| `j4k.candycrush.GameSession` | Une partie : joue un coup complet (échange, vagues, réactions en chaîne), tient le score, le multiplicateur, les coups, les objectifs et l'état de fin ; rejouer et mélanger. |
| `j4k.candycrush.TurnResult` | Résultat d'un coup (`TurnOutcome`, liste de `Wave`) et état de la partie (`GameStatus`). |

### Présentation (`j4k.candycrush.ui` et `Main.kt`)

| Classe | Rôle |
|---|---|
| `Main.kt` | Point d'entrée (`j4k.candycrush.MainKt`) : fenêtre, assemblage des vues, touches de débogage. |
| `GameAssets` | Chargement des images, planches de bonbons et polices. |
| `ScreenLayout`, `Timings` | Dimensions de l'écran et durées des animations. |
| `BoardView` | Affichage de la grille et animations (échange, suppression, chute, arrivée des nouveaux bonbons, points). |
| `HudView` | Coups restants, objectifs, score, multiplicateur. |
| `SwipeInput` | Geste « appuyer et glisser » sur la grille. |
| `GameController` | Enchaîne logique et animations, verrouille les gestes pendant les animations, affiche l'écran de fin. |
| `SettingsMenu`, `ImageButton` | Menu de réglages et boutons à images (normal / survol / clic). |
| `EndScreen` | Écran de fin « Bravo ! » / « Perdu ! » avec « Rejouer » et « Nouvelle grille ». |
| `SoundEffects`, `MusicPlayer` | Effets sonores et musique de fond. |

### Tests (`src/commonTest/kotlin`)

`TileTest`, `RowTest`, `GameFieldTest`, `LevelTest`, `PositionGridTest`, `GameMechanicsAlignmentTest`,
`GameMechanicsDropTest`, `GameSessionTest`. Ils ne dépendent ni du hasard ni de l'affichage : les bonbons
de remplissage sont fournis par une source déterministe injectée (`tileStore`, `randomTileSource` de `Level`).
Le test de défaite s'appelle `defeatWhenNoMovesLeftAndObjectiveNotReached`.

## Choix faits là où le cahier des charges laisse la liberté

- **Déroulement d'un coup** : `GameSession.play` calcule tout le coup d'un seul tenant (toutes les vagues) et
  renvoie la liste des vagues ; la présentation se contente ensuite de les animer, puis se recale sur la grille réelle.
  Ainsi l'affichage ne peut pas désynchroniser la grille.
- **Multiplicateur de la première vague** : ×2 si l'échange forme au moins deux alignements distincts
  (deux alignements identiques, vus depuis les deux cases échangées, ne comptent qu'une fois).
- **Écriture hors grille** : `Row.set` et `GameField.set` hors limites sont sans effet ; `swapTiles` ne fait rien
  si une des positions est hors grille (évite d'introduire `OutOfSpace` dans la grille).
- **`isSwapAllowed`** suit EF-03 à la lettre et ne vérifie pas que les cases sont voisines ; cette vérification
  (EF-02) est faite par `GameSession.play`.
- **`Move` et `InsertMove`** sont des classes imbriquées de `GameMechanics`, avec des alias de type dans
  `j4k.candycrush` pour qu'on puisse aussi les écrire sans préfixe.
- **Ordres** : `listEmptyCells` liste les trous ligne par ligne de haut en bas, puis de gauche à droite ;
  à ligne égale, les insertions sont rangées de gauche à droite.
- **Réserve et hasard** : `Level` reçoit en paramètre optionnel la source du hasard (`randomTileSource`),
  pour les tests. Après « Nouvelle grille », la réserve est laissée dans son état du moment.
- **Animations** : échange 0,2 s, suppression 0,2 s, chute 0,25 s par ligne (une colonne de 9 cases se remplit
  en moins de 3 s), points en 1 s, multiplicateur en 1,5 s.
- **Sons** : le son de combo est joué dès que le multiplicateur d'une vague vaut au moins ×2 ; `drop_ground.mp3`
  n'est pas utilisé.
- **Musique** : chargée en flux au premier démarrage ; chaque morceau est suivi du suivant après sa durée.
- **Menu de réglages** : il reste accessible pendant l'écran de fin ; « Mélanger » et « Recommencer » ferment
  alors l'écran de fin.

## Écarts par rapport au cahier des charges

- Aucun écart volontaire sur les exigences. La configuration Gradle n'a pas été modifiée et aucune dépendance
  externe n'a été ajoutée (les coroutines `kotlinx.coroutines` sont déjà fournies par KorGE).
- Sur un écran de faible hauteur, Windows peut réduire la fenêtre (par exemple 540 × 700) ; la résolution
  virtuelle 810 × 1440 est conservée et l'image est mise à l'échelle.
- Lors des essais, à la fermeture de la fenêtre, le processus s'est terminé avec le code -1, sans exception
  dans le journal ; Gradle le signale alors par « runJvm FAILED ».
- Le jeu au toucher repose sur la conversion du toucher en événements souris par le système ; il n'a pas été
  vérifié sur écran tactile.
