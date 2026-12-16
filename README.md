# Candy Crush Clone

Clone match-3 réalisé en Kotlin multiplateforme avec KorGE 3.4.0. Le jeu comprend un niveau fixe, une grille de 5 colonnes sur 9 lignes, une réserve de bonbons, 42 coups et les objectifs de collecte A = 18 et C = 22.

## Lancer et tester

Avec JDK 17, depuis la racine du projet :

```shell
./gradlew runJvm
./gradlew jvmTest
```

Sous Windows, les commandes équivalentes sont `.\gradlew.bat runJvm` et `.\gradlew.bat jvmTest`.

## Organisation

- `j4k.candycrush.model` : `Tile`, `TileCell`, `Row`, `GameField` et `Level` modélisent les cases, la grille et sa réserve. La notation texte des grilles sert aussi aux tests.
- `j4k.candycrush.math` : `PositionGrid` convertit les positions de cases et les coordonnées écran.
- `j4k.candycrush.GameMechanics` : échanges, détection des alignements, chute, remplissage et insertion.
- `j4k.candycrush.GameSession` : résolution complète d'un coup, réactions en chaîne, score, multiplicateurs, objectifs, victoire, défaite, rejouer et nouvelle grille. Cette logique ne dépend pas de KorGE.
- `j4k.candycrush.MainKt` : point d'entrée et présentation KorGE : ressources, interface, entrées, animations et audio.
- `src/commonTest/kotlin` : tests de modèle, mécanique, réserve, score et états de partie.

Les images, polices bitmap, effets sonores et morceaux utilisés sont fournis dans `src/commonMain/resources/`.

## Choix et écarts

- Les tests déterministes injectent une source de bonbons à `GameSession`; sans source injectée, le niveau fournit les bonbons de sa réserve puis un tirage parmi A à E.
- Les dimensions virtuelles sont de 810 × 1440, présentées dans une fenêtre PC de 540 × 960.
- L'interface et les animations sont implémentées dans la scène d'entrée; la logique du jeu reste testable séparément.
- La grille mélangée est remplie de gauche à droite et de haut en bas, en refusant tout tirage qui créerait un alignement avec les cases déjà posées.
- Aucun paquet ou outil externe supplémentaire n'a été ajouté au projet.

La validation automatique et l'essai visuel doivent être exécutés localement avec les commandes ci-dessus; l'environnement d'édition utilisé pendant la réalisation a refusé le lancement des processus Gradle.
