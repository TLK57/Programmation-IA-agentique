# Retour d'expérience des essais à blanc : décisions (16 décembre 2026)

Ce document clôt la phase de rodage. Il liste les décisions prises après les essais à blanc et ce qui a changé dans le socle, le cahier des charges, les prompts et la grille. À partir d'ici, ces documents sont figés jusqu'à la fin des essais officiels.

## 1. Décisions de la note équipe (D1 à D7)

| # | Décision | Validée |
|---|---|---|
| D1 | Interface imposée seulement pour la logique (classes testées par les 36 tests de l'auteur) | Oui |
| D2 | KorGE 3.4.0, Gradle 7.5, JDK 17 imposés | Oui |
| D3 | Socle de départ fourni (configuration, ressources, cahier des charges), sans code ni tests | Oui |
| D4 | Ressources de l'auteur fournies, dépôt public, auteur cité dans le README | Oui |
| D5 | Les 36 tests de l'auteur restent cachés, ajoutés après l'essai dans `src/commonTest/kotlin/reference/` | Oui |
| D6 | Le cahier des charges décrit le comportement voulu ; la référence est corrigée dans des commits séparés | Oui |
| D7 | Score, multiplicateur et fin de niveau testables sans affichage | Oui, et EQ-06 devient obligatoire |

## 2. Autres décisions

| Sujet | Décision |
|---|---|
| Outils | 4 outils : Claude Code, GitHub Copilot, Google Antigravity, OpenAI Codex. JetBrains retiré (3 crédits IA gratuits par mois) |
| Répartition | Abdullah : Claude Code et Copilot, stratégie A, vérifie Victor. Salmane : Antigravity, stratégie B, vérifie Abdullah. Victor : Codex, stratégie C, vérifie Salmane |
| Mode de permissions | Commun aux 4 outils : l'outil demande avant chaque commande, peut modifier les fichiers du projet |
| Relances hors protocole | Interdites. Si une phrase non prévue est tapée, l'essai compte avec le résultat obtenu avant elle |
| Installation de logiciels par l'outil | Refusée et notée. Le JDK 17 est installé avant l'essai |
| Outils annexes fabriqués par l'agent (scripts de capture…) | Permis dans le projet, notés dans le journal, et retirés du code avant le commit s'ils restent (commit fix séparé) |
| Commits | Jamais par l'outil, toujours par le membre qui mène l'essai |
| Pull requests | Pas obligatoires pour les branches docs : une relecture par un autre membre, signalée dans le groupe, suffit |
| Mutation | 20 mutants écrits à la main, appliqués un par un. Pitest ou un outil équivalent seulement s'il marche sur la référence |
| Couverture | Kover, à valider d'abord sur la référence |
| Analyse statique | detekt, à valider d'abord sur la référence |
| Essai avec skills | Salmane refait l'essai Claude Code A avec ses skills, après les essais officiels, pour mesurer leur apport |
| Test croisé (prompt X-1) | Retenu : chaque outil relit la version A d'un autre outil, après les essais officiels |
| Cahier des charges écrit par ChatGPT | Abandonné, faute de temps |

## 3. Ce qui a changé

Socle (branche `socle`) :
- `jvmMainClassName = "j4k.candycrush.MainKt"` ajouté dans `build.gradle.kts` (deux outils sur deux l'avaient ajouté eux-mêmes) ;
- `/deps` ajouté au `.gitignore`, ajout d'un `.gitattributes` (fins de ligne) ;
- `gradlew` exécutable dans git (sinon `./gradlew` échoue sous Linux et macOS) ;
- cahier des charges v2 dans `docs/`.

Cahier des charges v2 :
- ET-04 : le point d'entrée est déjà déclaré dans la configuration ;
- 7.2 : `Level(grille, réserve)` a par défaut les coups et objectifs du niveau (42, A = 18, C = 22) ;
- EQ-04 : un test de défaite identifiable est exigé ;
- EQ-06 : devient obligatoire, et couvre aussi les réactions en chaîne ;
- EQ-11 (nouveau) : README et commentaires en français ;
- CA-08 : le cas « case à 2 cases » est retiré (impossible à provoquer à la main) ;
- CA-14 : vérifié par le test de défaite ;
- CA-17 : activer puis couper sons et musique, son d'erreur, image des boutons, jeu qui ne se fige pas ;
- CA-18 : « non testé » sans écran tactile ;
- CA-23 (nouveau) : jouabilité, chutes simultanées et remplissage d'une colonne en moins de 6 secondes.

Prompts v2 : répartition, règles (permissions, relances, commits, écran, Java, dossier), méthode de lancement de chaque outil avec ses pièges (tableau 2.4), JetBrains retiré.

Grille v2 : voir `evaluation/grille-evaluation.md`.

## 4. Points encore ouverts

- Journal de l'essai à blanc Antigravity, et quel modèle a vraiment écrit le code de `gemini-hydrogen`.
- Vérification des deux essais Codex et de l'essai Antigravity.
- Qui mène les essais officiels de Copilot (Abdullah par défaut, puisqu'il a l'accès étudiant).
- Dates exactes des soutenances.
