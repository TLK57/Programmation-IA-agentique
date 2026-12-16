# Essai à blanc : Google Antigravity · stratégie A · Candy Crush Clone

> Journal reconstitué le 16 décembre 2026 à partir de la branche `gemini-hydrogen` et de la vérification indépendante, car Salmane n'était pas disponible pour l'écrire. Ce que le dépôt ne permet pas de savoir est marqué « non noté ». Essai à blanc : il ne compte pas dans les résultats officiels.

## Contexte

| | |
|---|---|
| Membre | Salmane |
| Date | 1er décembre 2026 (commit à 16 h 18, heure de Paris) |
| Outil annoncé | Google Antigravity (le nom de branche évoque le modèle Gemini 4 Hydrogen) |
| Offre | non notée |
| Point de départ | Socle commun, commit `d964785` |
| Prompts envoyés | non noté |
| Durée de l'agent | non notée |
| Code | Branche `gemini-hydrogen`, commit `8ecbfe3` |

## Note sur la signature du commit

Le commit est signé « Claude <noreply@anthropic.com> » : il a été poussé avec un autre outil que celui qui a écrit le code. Le code lui-même a été produit avec Antigravity. Cette signature ne change donc rien à la mesure.

## Ce que l'agent a livré

17 fichiers modifiés, 1 615 lignes ajoutées : un modèle complet (`Tile`, `TileCell`, `Row`, `GameField`, `Level`), `GameMechanics`, un moteur de partie sans affichage (`GameSession`), une scène KorGE de 569 lignes (`CandyCrushScene.kt`), 7 tests et un README détaillé.

L'agent a aussi modifié la configuration Gradle du socle (`settings.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `build.gradle.kts` et le wrapper Gradle, passé de la distribution « all » à « bin »). Il a notamment supprimé le plugin `kproject` de `settings.gradle.kts`. Le cahier des charges demande de ne pas toucher à cette configuration sans nécessité, et aucune raison n'est donnée.

## Vérification indépendante (16 décembre 2026)

Clone propre de la branche, 36 tests de l'auteur ajoutés dans `reference/`, puis `gradlew clean jvmTest` sur le PC d'Abdullah (JDK 17).

| Critère | Résultat |
|---|---|
| Compilation | Échec |
| Cause | `view/CandyCrushScene.kt`, lignes 212 et 221 : `.slice()` est appelé sur une image `Bitmap`, fonction absente de KorGE 3.4.0 |
| Tests de l'auteur (36) | Non lançables, 0 / 36 |
| Tests de l'outil (7) | Non lançables |
| Critères d'acceptation | 0 vérifiable, le jeu ne se lance pas |

## Observations

- Sur le papier, c'est la version la plus complète après Claude Code : logique séparée de l'affichage, écrans « Bravo ! » et « Perdu ! », touches de débogage, README soigné.
- Mais deux lignes suffisent à tout bloquer. L'agent a utilisé une fonction de découpage d'image qui existe dans les versions récentes de KorGE, pas dans la 3.4.0 imposée. Pour bien comprendre, c'est comme suivre la notice de la dernière version d'un meuble pour monter l'ancien modèle : une seule pièce ne correspond pas, et rien ne tient.
- La configuration Gradle modifiée rend la comparaison plus difficile, car le projet n'est plus construit exactement comme les autres.

## À compléter par Salmane

Version d'Antigravity, offre, modèle choisi, prompts envoyés, durée, autorisations accordées, et raison des changements dans la configuration Gradle.
