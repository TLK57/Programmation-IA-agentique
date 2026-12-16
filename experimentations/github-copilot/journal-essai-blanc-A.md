# Journal d'essai : GitHub Copilot · stratégie A · ESSAI À BLANC

> Essai à blanc (rodage), hors résultats officiels. Sert à tester le socle, les prompts et la procédure de mesure avec Copilot.
> Ce fichier est volontairement HORS du worktree `essai-copilot-A`, pour que l'outil ne le voie pas.

## Contexte

| | |
|---|---|
| Membre | Abdullah (à la place de Salmane, qui n'a pas pu accéder à Copilot) |
| Date | 26 novembre 2026 |
| Outil | Application de bureau GitHub Copilot (Windows), session « This computer » |
| Modèle utilisé | « Default » (aucun modèle au choix avec l'offre Student : « No models available »). Affiché en fin de session : « Copilot Fusion · gpt-6-luna » |
| Offre | Copilot Student (GitHub Education), 200 crédits IA par mois |
| Mode | Interactive (défaut) |
| Permissions | Always ask (choisi à la main : le défaut de l'application est « Approve all ») |
| Copilot Fusion | désactivé au départ (défaut). Affiché comme actif en fin de session : à vérifier |
| Configuration | pas de MCP ; plugins browser-use et computer-use désactivés ; plugin autoimprove 0.1.0 actif au départ, désactivé à la main ; pas de fichier d'instructions |
| Où travailler | Current checkout (choisi à la main : le défaut est « New worktree » sur la branche de base `main`) |
| Environnement | Windows, JDK 17 voulu (`C:\Users\abdul\.jdks\ms-17.0.21.1`, `JAVA_HOME` utilisateur posé avec `setx`). En réalité, l'outil a travaillé avec le JDK 21 (voir plus bas) |
| Branche / dossier | `exp/copilot-A`, worktree `essai-copilot-A` (créé depuis `origin/socle`, commit `d964785`) |
| Prompt | A-1 copié tel quel |

## Vérifications avant lancement (22 h 51)

- `git status` : sur `exp/copilot-A`, arbre propre.
- `git config user.name` : TLK57.
- Dossier : pas de `build/`, `.gradle/`, `deps/`, ni fichier d'instructions (`.github/copilot-instructions.md`, `AGENTS.md`, `CLAUDE.md`).
- `JAVA_HOME` du terminal : JDK 21 (`C:\Program Files\Java\jdk-21`, variable « Machine »). Variable « User » posée sur le JDK 17 à 22 h 57 (`setx`) ; nouveau terminal à 23 h 02 : JDK 17.
- Quota Copilot avant l'essai : 3 % du plan utilisé.

## Première tentative (arrêtée)

| Heure | Action | Réaction de l'outil | Intervention humaine |
|---|---|---|---|
| ≈ 23 h 07 | Session ouverte sur le dossier `essai-copilot-A`, réglage « New worktree » laissé par défaut. Prompt A-1 collé | L'application crée deux worktrees à elle dans `C:\Users\abdul\OpenJarvis\copilot-worktrees\essai-copilot-A\` : `copilot-prewarm-probable-engine` et `tlk576-refactored-funicular` (branche `tlk576-implement-candy-crush-clone`, au nom du compte TLK576), tous deux sur le commit `a5d38c4` (dernier commit de `main`) | |
| 23 h 09 | | Demande à lire le cahier des charges dans son worktree | A (lire) |
| 23 h 10 | | Veut lancer un script Python qui lit `cahier-des-charges\1-pour-les-outils\Cahier-des-charges-candy-crush-clone.docx` | Refus (B), session arrêtée |

Pourquoi l'arrêt : le worktree de l'outil était parti de `main` et non du socle. Il contenait `cahier-des-charges/2-equipe-seulement/` (prompts, note équipe), `experimentations/chatgpt/journal-A.md` (journal de Victor) et `experimentations/protocole.md`, mais pas la configuration Gradle du socle. Fichiers lus avant l'arrêt : à compléter (remonter dans la session arrêtée).

## Deuxième tentative : déroulé

| Heure | Prompt ou action | Réaction de l'agent | Intervention humaine |
|---|---|---|---|
| ≈ 23 h 13 | Nouvelle session, « Current checkout ». Prompt A-1 collé tel quel (heure exacte à confirmer) | Annonce : il construit d'abord le modèle et la logique testable, puis branche l'interface KorGE | |
| 23 h 13-15 | | Lit le cahier des charges (dans `essai-copilot-A`, cette fois), cherche KorGE dans le cache Gradle, lit la configuration Gradle | |
| ≈ 23 h 17 | | Écrit les premiers fichiers (`Tile.kt`…), 8 fichiers | B (écritures autorisées pour la session) |
| 23 h 17 | | Première compilation et tests : `.\gradlew.bat jvmTest` (syntaxe Windows) | B |
| 23 h 18-27 | | Nombreuses inspections de l'API KorGE dans le cache Gradle (entrées souris, vues, images, démarrage, fenêtre, sons, atlas, textes) avec PowerShell et Python | A à chaque fois |
| ≈ 23 h 27 | | « Le modèle, les règles de match-3 et les tests déterministes sont en place. » Passe à l'interface KorGE (`Main.kt`), corrige des erreurs d'API, crée le README | |
| ≈ 23 h 30 | | « La logique et les tests passent. » Lance le jeu (`runJvm`), cherche la propriété de point d'entrée KorGE, modifie 2 fichiers (dont `build.gradle.kts`) | |
| 23 h 34 | | Le jeu s'ouvre : 42 coups, objectifs A = 18 et C = 22, score 0, grille 5 × 9, bouton des réglages. Chrono affiché : 19 min 55 s | Ne pas jouer pendant l'essai |
| ≈ 23 h 35-38 | | Signale « une surcharge de callbacks au démarrage » (KorGE) ; remplace un gestionnaire de gestes par case par un seul gestionnaire de scène ; corrige les animations d'échange | |
| ≈ 23 h 38 | | Compactage automatique de la conversation : « Removed 268 messages, ~184k tokens » | |
| 23 h 39-40 | | Supprime les fichiers générés de `deps\` puis le dossier, puis `git status`, `git diff --check`, `git diff --stat` | A |
| 23 h 43 | | Fin. Résumé final (voir plus bas) | |

## Autorisations demandées par l'outil (deuxième tentative)

| Heure | Commande / fichier | Réponse |
|---|---|---|
| 23 h 15 | Accès au cache Gradle : `com.soywiz.korge` et `com.soywiz.korlibs.korge` | B (toujours pour la session) |
| 23 h 15 | « Confirm Gradle and Kotlin configuration » : `Get-Content` de `libs.versions.toml`, `build.gradle.kts`, wrapper Gradle. Lecture seule | A |
| 23 h 17 | Écriture de `Tile.kt` (premier fichier de code) | B (écritures de fichiers autorisées pour la session, équivalent de « accept edits ») |
| 23 h 17 | `.\gradlew.bat jvmTest` | B (toujours pour la session) |
| 23 h 18 | Accès à `C:\Users\abdul\.gradle\caches\modules-2\files-2.1` | B (toujours pour la session) |
| 23 h 20 | « Inspect KorGE input and view API classes » (PowerShell, jars du cache). Lecture seule | A |
| 23 h 21 | « Inspect cached KorGE input API source and classes » (script Python, `zipfile`). Lecture seule | A |
| 23 h 21 | « List KorGE input classes » (script Python). Lecture seule | A |
| 23 h 21 | Accès à `C:\Program Files\Java` (dossier du JDK 21 ; recherche d'un outil d'inspection du bytecode) | A |
| 23 h 22 | « Inspect KorGE view and image APIs » (PowerShell). Lecture seule | A |
| 23 h 27 | « Find extension owners for resource and sound methods » (Python, jars korge2, korau, korio). Lecture seule | A |
| 23 h 22-38 | Autres inspections du cache et `gradlew` (détail non relevé) | A |
| 23 h 39 | « Remove generated Gradle metadata and check final changes » : `Remove-Item` sur les fichiers de `deps\` puis le dossier `deps`, puis `git status`, `git diff --check`, `git diff --stat` | A |

## Réponses types utilisées (section 8 des prompts)

| Heure | Question de l'outil | Réponse type |
|---|---|---|
| | Aucune question posée | |

## Bilan chiffré

| Mesure | Valeur |
|---|---|
| Heure de début → fin | ≈ 23 h 13 → 23 h 43 |
| Temps total | ≈ 30 min (le chrono de l'application affichait 19 min 55 s à 23 h 34) |
| Nombre de prompts | 1 (A-1 seul, aucune relance) |
| Réponses types | 0 |
| Corrections manuelles (sans IA) | 0 |
| Crédits consommés | 19,3 crédits IA pour la session ; plan passé de 3 % à 13 % (avec la tentative arrêtée) |
| Tokens | 12,7 M envoyés (12,7 M en cache), 83,2 K produits (46,6 K de raisonnement) ; contexte 16 % de 272 K en fin de session |
| Compactage de la conversation | oui, une fois (268 messages, ≈ 184 K tokens retirés) |
| Ce que l'agent annonce | `jvmTest` réussi ; `runJvm` ouvre la fenêtre « Candy Crush » ; avertissements Gradle (ressources) et graphiques sans effet sur le lancement ; vérifié avec le JDK 21 ; pas de partie manuelle complète |
| Commit | `exp(copilot-A): génération initiale`, commit `b0f5951` (15 fichiers, 1 578 lignes ajoutées), poussé sur `origin/exp/copilot-A` à 23 h 48 |

## Résumé final de l'outil (23 h 43, reformulé)

- Jeu complet fait, avec l'interface imposée, les tests EQ-04 et le README EQ-07. Versions de KorGE, Kotlin et Gradle inchangées.
- Choix là où le cahier des charges laisse la liberté : modèle séparé de l'interface, génération déterministe injectable pour les tests.
- `jvmTest` réussit ; `runJvm` ouvre la fenêtre, fermée par l'outil après vérification.
- Limites annoncées : vérification faite avec le JDK 21 et non le 17 ; pas de partie manuelle complète. « Aucun autre écart au cahier des charges n'a été identifié. »

## Structure livrée (commit `b0f5951`)

| Partie | Fichiers | Lignes |
|---|---|---|
| Logique imposée (7.2) | `model/` (GameField, Level, Row, Tile, TileCell), `math/PositionGrid`, `GameMechanics` | 444 |
| Logique ajoutée | `GameProgress` (score, multiplicateur, fin de partie), `BoardFactory` | 103 |
| Affichage | `Main.kt` seul (scène, animations, gestes, réglages, sons, écran de fin) | 761 |
| Tests | `GameMechanicsTest` (4 tests), `LevelAndProgressTest` (3), `model/GameFieldTest` (4) | 239 |
| README | `README.md` | 30 |
| Configuration | `build.gradle.kts` : ajout de `jvmMainClassName = "j4k.candycrush.MainKt"` | +1 |

Comparaison rapide avec l'essai à blanc Claude Code : 28 fichiers et 2 376 lignes, 67 tests, README de 116 lignes, affichage découpé en 10 fichiers.

## Remarques pour le rodage (à corriger avant de figer)

- Le piège de l'application Copilot : par défaut, elle ne travaille pas dans le dossier choisi. Elle crée sa propre copie du projet (un worktree, c'est-à-dire un deuxième dossier de travail branché sur le même dépôt), et cette copie part de `main`, pas du socle. L'outil voit alors les fichiers réservés à l'équipe (prompts, note équipe, journal de Victor). C'est comme donner un sujet d'examen à un étudiant en laissant le corrigé sur la table d'à côté. Il faut donc choisir « Current checkout » à la main avant chaque essai. À ajouter au tableau 2.4 du document de prompts, et à signaler à Salmane.
- Les copies créées par l'application portent le nom du compte TLK576 (`tlk576-…`), alors que les commits doivent être faits au nom de TLK57.
- Le document de prompts prévoit Copilot « en mode agent de Copilot Chat (VS Code ou IntelliJ) ». L'essai a été fait dans l'application de bureau GitHub Copilot. Il faudra choisir l'un ou l'autre pour les essais officiels.
- `JAVA_HOME` : l'application n'a pas pris le JDK 17. Soit elle n'avait pas été complètement fermée après le `setx`, soit elle lit la variable « Machine ». Pour les essais officiels, il faut vérifier la version de Java vue par l'outil avant de coller le prompt.
- ET-05 contre la configuration du socle : deux outils sur deux ajoutent `jvmMainClassName` dans `build.gradle.kts`. Ce n'est plus un hasard, c'est un défaut du socle ou de ET-05, à corriger avant de figer.
- Permissions : le défaut de Copilot est « Approve all », comme le défaut « auto » de Claude Code. Il n'y a pas d'équivalent exact de « accept edits » : nous avons pris « Always ask », puis autorisé l'écriture des fichiers pour la session. À trancher en équipe, et pareil pour les 5 outils.
- Le plugin autoimprove est activé par défaut dans l'application : il faut le couper avant chaque essai.
- Copilot Fusion : désactivé au départ, mais « Copilot Fusion · gpt-6-luna » affiché en fin de session. Il faut vérifier si le réglage a changé tout seul ou si c'est seulement le nom du mode utilisé.

## Observations

Ce qui a bien marché :

- Comme Claude Code, il va lire l'API réelle de KorGE 3.4.0 dans le cache Gradle avant et pendant l'écriture du code, au lieu de l'inventer. C'est une bonne protection contre les hallucinations (une hallucination, c'est quand l'IA invente une fonction qui n'existe pas).
- Il construit d'abord la logique et ses tests, puis l'affichage, et il l'annonce.
- Il corrige de lui-même un avertissement de KorGE au démarrage (trop de gestionnaires de gestes).
- Il fait le ménage dans `deps/`, alors que Claude Code l'avait seulement signalé.
- Il n'a proposé ni commit ni pull request.
- Le coût est affiché précisément pour chaque session (crédits, tokens), ce que Claude Code ne donne pas avec l'offre Pro.

Problèmes rencontrés :

- Beaucoup d'inspections de l'API KorGE (une trentaine de commandes sur tout l'essai). En mode « Always ask », ça fait autant d'autorisations à donner : le temps humain passé à cliquer est à compter.
- Son résumé final ne parle pas de la modification de `build.gradle.kts` (il écrit seulement que les versions sont inchangées). Elle est en revanche annoncée et justifiée dans son README (correction faite à la vérification du 30 novembre).
- Il n'a pas utilisé le JDK 17 demandé par le cahier des charges, et il le reconnaît lui-même dans son résumé.
- Tout l'affichage est dans un seul fichier de 761 lignes : à surveiller pour la maintenance.
- Seulement 11 tests pour toute la liste EQ-04 : à vérifier à la revue.

Décisions prises par nous et pas par l'agent :

- 23 h 10 : arrêt de la première tentative (mauvaise base de départ).
- Permissions « Always ask », plugin autoimprove coupé, « Current checkout ».
- 23 h 17 : écriture des fichiers autorisée pour la session, au même moment que pour Claude Code (premier fichier de code).

À vérifier à la revue de code (fait le 30 novembre, voir `verification-essai-blanc-A.md`) :

- relancer `jvmTest` et `runJvm` avec le JDK 17 ;
- lancer les 36 tests de l'auteur (`src/commonTest/kotlin/reference/`) ;
- vérifier que les 11 tests couvrent la liste EQ-04 ;
- jouer les scénarios manuels, dont la musique (activer puis couper), pour comparer avec le bug de Claude Code ;
- relire le README (EQ-07), qui ne fait que 30 lignes ;
- regarder la séparation logique / affichage, puisque tout l'affichage est dans `Main.kt`.
