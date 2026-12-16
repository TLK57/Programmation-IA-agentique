# Essai à blanc n° 2 : Codex (OpenAI) · stratégie A · Candy Crush Clone

> Journal reconstitué le 16 décembre 2026 à partir de la branche `exp/chatgpt-A2` et de la vérification indépendante, car Victor n'était pas disponible pour l'écrire. Ce que le dépôt ne permet pas de savoir est marqué « non noté ». Essai à blanc : il ne compte pas dans les résultats officiels.

## Contexte

| | |
|---|---|
| Membre | Victor |
| Date | 8 décembre 2026 (commit à 00 h 10, heure de Paris) |
| Outil | Codex (OpenAI), extension pour Visual Studio Code, sous Windows (même installation que l'essai n° 1) |
| Modèle | non noté |
| Offre | ChatGPT Plus (comme l'essai n° 1) |
| Point de départ | Socle commun, commit `d964785` (branche `socle` avant la v2) |
| Prompts envoyés | 1 (d'après le message du commit) |
| Durée de l'agent | non notée |
| Code | Branche `exp/chatgpt-A2`, commit `545cf7a` |

## Pourquoi un deuxième essai

Le premier essai (25 novembre) ne compilait pas, avec environ 60 erreurs, parce que le bac à sable de Codex coupe le réseau : Gradle ne pouvait pas télécharger KorGE et l'agent a codé sans jamais compiler. Ce deuxième essai sert à voir si Codex fait mieux avec un seul prompt, sans relance hors protocole.

## Ce que l'agent a livré

| Fichier | Lignes | Rôle |
|---|---|---|
| `model/Board.kt` | 93 | `Tile`, `Row`, `GameField` et `Level` réunis dans un seul fichier |
| `GameMechanics.kt` | 74 | Échanges, alignements, chutes et insertions |
| `GameProgress.kt` | 28 | Score, objectifs, coups, victoire ou défaite |
| `math/PositionGrid.kt` | 15 | Conversion entre cases et pixels |
| `Main.kt` | 117 | Scène KorGE, images, boutons |
| `GameLogicTest.kt` | 66 | 5 tests de la logique, sans fenêtre |
| `README.md` | 17 | Lancement, organisation, choix et écarts |
| `deps/` | 7 | Fichiers générés par Gradle, commités par erreur |

En tout : 9 fichiers et 417 lignes, soit quatre à six fois moins que Claude Code (2 376 lignes) ou Copilot (1 578 lignes).

L'agent annonce lui-même ses manques dans le README : sons et musique non branchés « faute d'une API audio vérifiée dans l'environnement », animations simplifiées, et glisser-déposer remplacé par un clic sur deux cases.

## Vérification indépendante (16 décembre 2026)

Clone propre de la branche, 36 tests de l'auteur ajoutés dans `reference/`, puis `gradlew clean jvmTest` sur le PC d'Abdullah (JDK 17).

| Critère | Résultat |
|---|---|
| Compilation | Échec |
| Cause | `Main.kt`, lignes 65, 104, 107, 110 et 112 : `onClick` est appelé sur des objets qui ne sont pas des éléments d'interface KorGE (« receiver type mismatch ») |
| Tests de l'auteur (36) | Non lançables, 0 / 36 |
| Tests de l'outil (5) | Non lançables |
| Critères d'acceptation | 0 vérifiable, le jeu ne se lance pas |

## Observations

- Le problème de fond est le même qu'au premier essai : sans compilation possible dans son bac à sable, Codex code à l'aveugle. L'erreur est pourtant minuscule, cinq appels mal placés dans un seul fichier, qu'un compilateur aurait signalés en une seconde.
- L'agent est honnête : il dit clairement ce qu'il n'a pas fait. En revanche, il ne dit pas qu'il n'a pas pu compiler, alors que c'est l'information la plus importante pour le développeur.
- Il a commité le dossier `deps/`, généré par Gradle, que le socle v2 ignore désormais.

## Ce que ça change pour les essais officiels

Pour Codex, nous remplissons le cache de Gradle avant l'essai (`gradlew jvmTest` une fois dans le dossier), et nous vérifions au début de la session que l'agent arrive à compiler. Sans cela, la comparaison mesurerait le bac à sable de l'outil, pas l'outil lui-même.

## À compléter par Victor

Modèle affiché par Codex, heure de début et de fin, autorisations demandées, et éventuelles réponses types utilisées.
