J'ai écrit le README et relu le code. J'ai aussi passé en revue les critères de la section 9, ci-dessous. Résultat final : `./gradlew clean jvmTest` passe (143 tests, aucun échec), et `./gradlew runJvm` ouvre la fenêtre sans exception. Elle est en ce moment ouverte sur ton écran.

Une limite pèse sur toute la revue : je n'ai jamais pu jouer ni voir le jeu. Tous les critères « Manuel » sont donc **non vérifiés par moi**. Je ne peux qu'indiquer ce que le code prévoit.

**Travail de cette étape**
- **README (EQ-07)** : comment lancer le jeu et les tests, le rôle de chaque paquet et classe, les choix faits là où le cahier des charges laisse libre, et les écarts.
- **KDoc (EQ-08)** : chaque classe et méthode publique a son commentaire. Les règles sont des constantes nommées (`POINTS_PER_TILE`, `MIN_ALIGNMENT_LENGTH`, `DEFAULT_MAX_MOVES`…), il ne reste pas de code commenté, et la compilation ne donne aucun avertissement (EQ-09).
- **Correction de robustesse (EQ-10)** : un geste joué juste avant un « Recommencer » pouvait garder son animation active sur la grille remise à zéro. La remise à zéro annule maintenant l'animation au moment où elle s'exécute.

## Critères d'acceptation

| # | Respecté ? | Justification |
|---|---|---|
| CA-01 | Oui | `./gradlew clean jvmTest` donne BUILD SUCCESSFUL. Je ne l'ai pas refait depuis un clone neuf, mais `clean` repart de zéro. |
| CA-02 | Oui, partiellement | La fenêtre « Candy Crush » s'ouvre en portrait. Sur ton écran, Windows l'a ouverte en 540 × 700 au lieu de 960. |
| CA-03 | Oui | `git diff` ne montre aucune modification de la configuration Gradle ni des versions. |
| CA-04 | Probable | Les noms, paquets, paramètres et types suivent la section 7.2. Les alias `Move` et `InsertMove` couvrent les deux façons de les écrire. Je ne peux pas le prouver sans les tests indépendants. |
| CA-05 | Probable | Tous les comportements de la section 7.2 sont testés, y compris l'exemple exact de la réserve. Trois points restent incertains, faute de précision dans le cahier des charges : l'ordre de `listEmptyCells`, l'absence de contrôle de voisinage dans `isSwapAllowed`, et les écritures hors grille ignorées. |
| CA-06 | Prévu, non vérifié | Le code affiche la grille de la section 4.6, 42 coups, A = 18, C = 22 et score 0. |
| CA-07 | Prévu, non vérifié | Échange refusé : aller-retour animé, son d'erreur, aucun coup retiré. La partie logique est couverte par un test. |
| CA-08 | Prévu, non vérifié | Diagonale, cases éloignées ou hors grille : le geste est ignoré. La partie logique est couverte par un test. |
| CA-09 | Prévu, non vérifié | Coup retiré, suppression, chute et arrivée par le haut sont animés. La logique est testée. |
| CA-10 | Oui côté tests | La réserve est consommée de bas en haut avant le hasard (`LevelTest`). Non vérifié à l'écran. |
| CA-11 | Oui côté tests | Chaîne ×1, ×2, ×3 donnant 60 + 120 + 180 points (`GameSessionTest`). L'affichage de « x2 » n'est pas vérifié. |
| CA-12 | Prévu, non vérifié | Gestes verrouillés pendant les animations, puis affichage recalé sur la grille réelle. |
| CA-13 | Oui côté tests | Victoire testée, y compris au dernier coup. L'écran « Bravo ! » n'a pas été vu. |
| CA-14 | Oui | Le test `defeatWhenNoMovesLeftAndObjectiveNotReached` passe. |
| CA-15 | Oui côté tests | `restartRestoresGridReserveAndCounters` passe. Non vérifié à l'écran. |
| CA-16 | Oui côté tests | Le mélange donne une grille sans alignement et remet les compteurs à zéro (test scripté). |
| CA-17 | Non vérifié, risque | Menu, sons et images sont en place. **Risque sur la musique** : KorGE 3.4.0 ne permet pas d'attendre la fin d'un morceau, donc j'attends sa durée annoncée. Couper la musique l'arrête dans tous les cas. |
| CA-18 | Non testé | Pas d'écran tactile. Le toucher devrait marcher via la conversion en événements souris. |
| CA-19 | Oui | Dans la logique, le seul import KorGE est `Point` dans `PositionGrid` (vérifié par recherche). |
| CA-20 | Oui | 143 tests, déterministes, qui couvrent toute la liste d'EQ-04. La couverture et les mutations n'ont pas été mesurées. |
| CA-21 | Oui | Le README contient toutes les rubriques d'EQ-07. |
| CA-22 | Non mesuré | Je n'ai pas lancé detekt. La compilation ne donne aucun avertissement. |
| CA-23 | Prévu, non vérifié | Une vague tombe d'un seul bloc, et une colonne de 9 cases se remplit en environ 2,5 s, sous les 6 s demandées. |

**À vérifier en priorité en jouant :** la musique (CA-17), le geste et les animations (CA-07 à CA-12, CA-23), et les positions à l'écran (CA-06, menu, écran de fin).

Rien n'est commité, et le README est un nouveau fichier. Dis-moi si tu veux que je commite sur la branche `officiel/claude-code-B`.

---

La dernière fenêtre du jeu s'est fermée au bout d'environ 1 min 42 s. Comme aux trois lancements précédents, le journal ne contient aucune exception ni erreur du jeu. Le processus s'est arrêté avec le code -1, ce que Gradle marque « runJvm FAILED ». Le README signale déjà ce comportement.

Aucune grille en notation texte n'apparaît dans le journal, donc la touche `P` n'a pas été utilisée pendant cette session.

Le bilan des critères reste celui de mon message précédent : je n'ai toujours aucune observation de jeu, donc les critères « Manuel » restent non vérifiés. Rien n'est commité ; dis-moi si tu veux que je commite sur `officiel/claude-code-B`.