Le jeu est terminé. `./gradlew jvmTest` réussit (91 tests, 0 échec) et `./gradlew runJvm` ouvre la fenêtre « Candy Crush » sans erreur. J'ai fait des captures d'écran du jeu (départ, coup avec « +240 » et « x2 », menu ouvert, écran « Perdu ! ») et elles correspondent aux figures. Ces vérifications ont été faites avec une capture temporaire dans le code, retirée ensuite : la vraie souris n'a pas pu être testée ici.

Les fichiers ne sont pas commités, et aucun fichier Gradle n'a été modifié.

## Ce que j'ai fait
- **Logique, sans affichage KorGE** :
  - `model` (`Tile`, `Row`, `GameField`, `TileCell`, `Level` et `DefaultLevel`) et `math.PositionGrid`, avec l'interface imposée en 7.2.
  - `GameMechanics` : échange, alignements, chute, remplissage.
  - `game.GameSession` : calcule un coup entier (vagues, multiplicateur, score, objectifs, victoire ou défaite, rejouer, mélanger) sans ouvrir de fenêtre.
  - `input.SwipeDetector` : transforme un glisser en échange de deux cases voisines.
- **Présentation** (`view`, `audio`) : bonbons animés, compteurs en haut, score, « x2 », points qui montent, menu de réglages avec états survol et clic, écran de fin, sons, musique en boucle, touches de débogage P, D, S, R. Pendant une animation, les gestes sont ignorés ; « Rejouer » et « Mélanger » arrêtent l'animation et redessinent la grille à partir de la logique.
- **Tests** dans `src/commonTest/kotlin` : ils couvrent toute la liste EQ-04 et la défaite a son propre test, `defeatWhenNoMovesLeftAndObjectivesNotReached`. Aucun ne dépend du hasard.
- **README** en français, avec le contenu demandé en EQ-07.

## Choix là où le cahier des charges laisse la liberté
- **`Level`** : `Level(levelData, reserveData = null, maxMoves = 42, objectives = A×18 et C×22, tileSupplier = hasard)`. `TileObjective` est imbriquée dans `Level`, et un alias permet aussi d'écrire `TileObjective` seul. La réserve est de type `GameField?`.
- **`isSwapAllowed`** refuse aussi les cases qui ne sont pas voisines.
- **`getField`** arrondit vers le bas, pour qu'un pixel juste à gauche ou au-dessus de la grille tombe hors grille.
- **Écriture hors grille** : elle est ignorée sans erreur.
- **Multiplicateur ×2 au premier coup** : il s'applique dès que l'échange forme au moins deux alignements différents.
- **Mélanger** recharge aussi la réserve de départ.
- **Animations** : chute à 0,3 s par ligne (une colonne de 9 cases tombe en 2,7 s, sous la limite de 6 s). Les bonbons d'une vague tombent tous en même temps, les nouveaux arrivent par le haut en fondu.
- **Disposition** : cases de 121 px, grille commençant à 250 px du haut.

## Exigences non vérifiées ou écarts
- **Jeu au toucher (EF-38)** : il repose sur la conversion du toucher en souris faite par KorGE, mais je n'ai pas pu l'essayer sur un écran tactile.
- **Gestes à la souris, sons et musique** : le code compile et le jeu se lance, mais je n'ai pu ni glisser réellement un bonbon ni écouter le son. Ces points restent à vérifier en jouant.
- **Bonbons qui arrivent** : quand une colonne se remplit de plusieurs cases, les nouveaux bonbons partent au-dessus de la grille et passent brièvement, en fondu, sur la zone des compteurs.