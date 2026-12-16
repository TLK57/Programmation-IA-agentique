# Corrections apportées à l'application de référence

L'application de référence est le Candy Crush Clone de TobseF (branche master, commit 842c751), importé sans modification dans le premier commit. Le cahier des charges décrit le comportement voulu (décision D6) : nous avons donc corrigé la copie pour qu'elle le respecte, un écart par commit, afin que chaque correction reste lisible et réversible.

| Écart | Problème dans l'original | Correction | Fichiers |
|---|---|---|---|
| R1 | Objectif atteint seulement si collecté > objectif, alors que le compteur affiche déjà 0 | Victoire dès que collecté ≥ objectif (EF-28) | `LevelCheck.kt` |
| R2 | Même écran « Game Over » pour la victoire et la défaite | Titres distincts « Bravo ! » et « Perdu ! », victoire prioritaire (EF-30) | `Events.kt`, `LevelCheck.kt`, `GameOverComponent.kt` |
| R3 | Fin de niveau testée à chaque gain de points, parfois au milieu d'une réaction en chaîne | Testée une seule fois, quand la grille est stable (événement `FieldStableEvent`) (EF-27) | `Events.kt`, `GameFlow.kt`, `LevelCheck.kt` |
| R4 | Bonbon au croisement de deux alignements compté deux fois | Compté une fois (`distinct()`), l'interface de `getConnectedTiles` reste inchangée pour le test de l'auteur (EF-09) | `GameFlow.kt` |
| R5 | La grille reste jouable après l'écran de fin | La grille ne réagit plus jusqu'à « Rejouer » ou « Nouvelle grille » (EF-30) | `GameFlow.kt` |
| R6 | `getColumn` accepte un numéro de colonne négatif | Exception hors de la grille dans les deux cas | `GameField.kt` |
| R10 | Le bouton « Next » mélange la grille au lieu de charger un niveau | Boutons « Rejouer » et « Nouvelle grille » (EF-30, EF-32) | `GameOverComponent.kt`, `Button.kt` |
| Build | `gradlew` non suivi ni exécutable | Suivi et exécutable, dossier `deps` ignoré, comme le socle | `.gitignore`, `gradlew` |

Écarts laissés tels quels, car hors du périmètre du cahier des charges : R7 (thème « fruits » non utilisé), R8 (code mort), R9 (`minScore`, `maxTime`, `Wall` non utilisés), R11 (avertissements Gradle).

## À vérifier sur un PC avant de figer la référence

Ces corrections ont été écrites sans pouvoir lancer Gradle (pas de réseau vers les dépôts Maven dans l'environnement de préparation). Il faut donc :

1. lancer `.\gradlew.bat jvmTest` dans `application-reference` : les 36 tests de l'auteur doivent passer ;
2. lancer `.\gradlew.bat runJvm` et jouer une partie jusqu'à la victoire, puis une jusqu'à la défaite : bon titre, grille bloquée, boutons « Rejouer » et « Nouvelle grille » qui relancent bien une partie ;
3. activer puis couper la musique deux fois dans les réglages, pour comparer avec le défaut trouvé chez Claude Code (CA-17).
