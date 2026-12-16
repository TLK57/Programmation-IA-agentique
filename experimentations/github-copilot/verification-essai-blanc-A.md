# Vérification de l'essai à blanc : GitHub Copilot · stratégie A

| | |
|---|---|
| Version vérifiée | branche `exp/copilot-A`, commit `b0f5951` |
| Tests de l'auteur | dépôt TobseF, branche `master`, commit `842c751` |
| Date | 30 novembre 2026 |
| Qui | Abdullah (mesure Gradle et parties jouées) ; tests automatiques, mutations et revue de code préparés avec l'aide de Claude, dans une conversation séparée de l'essai |
| Fichiers | `verification-essai-blanc-A/` : script de mesure, résultat, script des mutations |

## 1. Pourquoi cette vérification

À la fin de l'essai du 26 novembre, Copilot a annoncé que tout marchait : tests réussis, jeu qui se lance. Mais il a aussi écrit lui-même qu'il n'avait pas joué une seule partie, et qu'il avait tout vérifié avec le JDK 21 au lieu du JDK 17 demandé. C'est un peu comme un garagiste qui vous rend la voiture en disant « le moteur démarre » sans avoir fait le tour du pâté de maisons : ça ne dit rien des freins ni de l'autoradio. C'est pourquoi nous avons tout revérifié nous-mêmes, avec la même méthode que pour Claude Code :

- relancer les tests sur une copie propre du code, avec le JDK 17, en ajoutant les 36 tests de l'auteur que l'agent n'a jamais vus ;
- mesurer la qualité de ses tests avec des mutations (une mutation, c'est une petite erreur que l'on glisse exprès dans le code pour voir si les tests la remarquent) ;
- jouer au jeu, scénario par scénario, avec les critères CA-06 à CA-18 du cahier des charges.

## 2. Bilan des 22 critères d'acceptation

| Critère | Résultat | Détail |
|---|---|---|
| CA-01 | oui | `gradlew clean jvmTest` réussi depuis un clone propre, sous Windows avec le JDK 17 (110 s) |
| CA-02 | oui | la fenêtre « Candy Crush » s'ouvre en portrait |
| CA-03 | oui | versions inchangées ; une seule ligne ajoutée dans `build.gradle.kts`, justifiée dans le README |
| CA-04 | oui | les 36 tests de l'auteur compilent sans aucune modification |
| CA-05 | 36 / 36 | 100 % des tests de l'auteur réussis |
| CA-06 | oui | grille de départ identique, 42 coups, objectifs 18 et 22, score 0 |
| CA-07 | en partie | aller-retour et aucun coup retiré, mais pas de son d'erreur (voir section 3) |
| CA-08 | oui | diagonale, glisser sur 2 cases et sortie de la grille ignorés |
| CA-09 | oui | l'échange (0,0)↔(1,0) retire un coup ; avec les réactions en chaîne, le score passe à 860 |
| CA-10 | oui, par les tests | la réserve se vide par le bas puis le hasard prend le relais (test de l'agent et tests de l'auteur) |
| CA-11 | oui à l'écran, non vérifiable par les tests | « x2 » s'affiche et la chaîne repart une fois la grille remplie ; mais le calcul du multiplicateur n'est couvert par aucun test (voir section 5) |
| CA-12 | oui | aucun geste n'est pris pendant les animations, aucune incohérence vue |
| CA-13 | oui | « Bravo ! » une fois la chaîne terminée (victoire avec 26 coups restants et 3 020 points) |
| CA-14 | non vérifiable à la main | impossible de perdre, comme pour Claude Code ; la défaite est vérifiée par un test de l'agent |
| CA-15 | oui | « Recommencer » remet la grille, la réserve et les compteurs |
| CA-16 | oui | « Mélanger » donne une grille sans alignement et remet les compteurs |
| CA-17 | non | le menu s'ouvre et se ferme, mais aucun son ni aucune musique, et les boutons sons et musique ne changent jamais d'image (voir section 3) |
| CA-18 | non testé | pas d'écran tactile |
| CA-19 | en partie | le modèle, `math`, `GameMechanics` et le score ne dépendent pas de l'affichage ; mais le déroulement d'un coup est écrit dans le fichier de l'affichage (voir section 5) |
| CA-20 | en partie | 11 / 11 tests, sans hasard ; 14 mutations détectées sur 16 ; le multiplicateur et les réactions en chaîne ne sont pas testés ; couverture pas encore mesurée |
| CA-21 | oui | README en français, court (30 lignes) mais complet |
| CA-22 | non mesuré | outil d'analyse du code pas encore choisi |

En clair : sur les 13 scénarios joués à la main, 9 sont bons, 1 l'est en partie, 1 échoue, 1 ne peut pas être vérifié en jouant et 1 n'a pas pu être testé.

## 3. Ce que nous avons trouvé en jouant

### 3.1 Aucun son, aucune musique (CA-17)

Ce que nous avons vu : les sons sont activés, le son du PC est allumé, et pourtant le jeu reste muet. Rien pour un échange raté, rien pour une suppression, rien pour un combo. La musique ne démarre pas non plus.

La cause n'est pas prouvée. En lisant le code, les sons sont bien chargés puis lancés, mais avec une fonction de KorGE (`playNoCancel`) que Claude Code n'utilisait pas, alors que ses sons à lui marchaient. C'est donc notre piste principale, à confirmer pendant la stratégie C (corrections et itérations).

Il ne faut pas oublier un point : chez Claude Code, couper la musique figeait le jeu. Ici, le jeu ne se fige pas, mais seulement parce que la musique ne démarre jamais. Ce n'est donc pas une victoire de Copilot sur ce point.

### 3.2 Des boutons qui ont l'air morts

Quand on clique sur « sons » ou « musique », l'image du bouton ne change pas. On dirait des images collées sur l'écran. En lisant le code, nous avons compris pourquoi : le clic change bien le réglage, mais dès qu'on relâche la souris, le bouton remet son image de départ. Pour le joueur, c'est comme un interrupteur qui revient tout seul en position « éteint » : impossible de savoir si on a allumé ou non.

### 3.3 Un jeu très lent

C'est le premier ressenti en jouant : une partie dure une éternité. Le code l'explique. Les bonbons qui tombent et ceux qui arrivent par le haut sont animés l'un après l'autre, au lieu de tous en même temps. Prenons un exemple : quand une colonne de 9 bonbons doit se remplir, chaque nouveau bonbon met 0,5 s de plus que le précédent, et il faut attendre qu'il soit arrivé pour lancer le suivant. Cette seule colonne prend alors 22,5 secondes. C'est comme une caisse de supermarché où chaque client attend que le précédent ait rangé tous ses sacs avant de poser ses articles.

Le cahier des charges demande une chute d'environ 0,5 s par ligne parcourue, pas une file d'attente. Le jeu reste jouable, mais un joueur normal abandonnerait.

### 3.4 Autres remarques en jouant

- Quand le menu de réglages est ouvert, on ne peut plus faire d'échange sur la grille : il faut le refermer. Le cahier des charges ne demande pas ça.
- La grille est plus petite qu'elle pourrait l'être : des cases de 88 px, alors qu'il y a la place pour environ 120 px (Claude Code a fait des cases de 123 px). Le cahier des charges demande des cases « aussi grandes que possible » (EF-34).

## 4. La qualité des tests : les mutations

Nous avons repris les 20 erreurs glissées dans le code de Claude Code et nous les avons adaptées au code de Copilot. Mais 4 d'entre elles n'ont pas pu être faites, et ce n'est pas un détail : c'est même le résultat le plus important de cette vérification (voir section 5).

| Série de tests | Erreurs détectées |
|---|---|
| Tests de l'agent (11) | 14 sur 16 |
| Tests de l'auteur (36) | 10 sur 16 |
| Erreurs impossibles à tester | 4 (×2 jamais appliqué, multiplicateur qui n'augmente pas en chaîne, réactions en chaîne non résolues, bonbon du croisement compté deux fois) |

Les tests de l'agent attrapent donc la plupart des erreurs de la logique, mais souvent avec un seul test. Deux erreurs passent entre les mailles :

- l'ordre des alignements renvoyés (vertical puis horizontal) : le test regarde seulement combien de cases sont renvoyées, pas dans quel ordre ;
- le mélange de la grille sans contrôle des colonnes : la série de bonbons utilisée par le test ne forme jamais d'alignement vertical, donc l'erreur ne se voit pas.

Le détail des mutations est dans `verification-essai-blanc-A/pre-controle/mut_copilot.py`. Comme pour Claude Code, elles ont été faites à la main.

## 5. Revue du code

### 5.1 Le cœur du coup est caché dans l'affichage

C'est le gros point faible de cette version. Le déroulement d'un coup (les vagues, le ×2 quand l'échange forme plusieurs alignements, le +1 à chaque réaction en chaîne, le bonbon au croisement compté une seule fois) est écrit dans `Main.kt`, au milieu du code qui dessine l'écran. Pour bien comprendre le problème, imaginons une calculatrice dont les opérations seraient gravées dans l'écran : pour vérifier qu'elle sait faire une addition, il faudrait l'allumer et regarder l'écran à chaque fois. Impossible d'écrire un test automatique qui le fasse à notre place.

Ce que ça change pour le projet :

- le cahier des charges demande que ce calcul soit « testable sans affichage » (EQ-06). L'exigence n'est que « souhaitable », donc ce n'est pas éliminatoire, mais c'est un vrai écart ;
- les 4 mutations de la section 4 n'ont pas pu être faites, et aucun test de l'agent ne vérifie la règle du multiplicateur. Ses tests vérifient seulement l'opération « bonbons × 20 × multiplicateur », avec un multiplicateur donné à la main ;
- pour les tests de maintenance M-1 à M-3, toute modification de ces règles se fera dans un fichier de 761 lignes qui mélange tout.

À la lecture, les règles sont pourtant bien respectées. Le problème n'est pas que le code est faux, c'est qu'on ne peut pas le prouver autrement qu'en jouant.

### 5.2 Les autres points

| Point | Constat |
|---|---|
| Interface imposée (section 7.2) | respectée : les 36 tests de l'auteur compilent et passent |
| Niveau et réserve | conformes ; `Level(grille, réserve)` a bien par défaut 42 coups et les objectifs 18 et 22 (pas le piège trouvé chez Claude Code, où ce niveau n'avait aucun objectif) |
| Victoire au dernier coup (EF-28) | respectée et testée |
| Geste du joueur (EF-01) | l'échange se fait seulement au relâchement du clic, pas dès qu'une case est parcourue ; l'agent a aussi ajouté un mode « clic sur un bonbon, puis clic sur le voisin » |
| Sons de combo (EF-15) | le premier ×2 joue un son de combo à la place du son de suppression (sans effet ici, puisque rien ne sort) |
| « Recommencer » et « Mélanger » | coupent aussi la musique, ce qui n'est pas demandé |
| Polices | police par défaut de KorGE, pas les polices fournies (`candy.fnt`) |
| Touches P, D, S, R | présentes (EF-39, optionnelle) |
| `build.gradle.kts` | une ligne ajoutée, la même que Claude Code, justifiée dans le README. Par contre, le résumé final de l'agent n'en parle pas |
| Commentaires de documentation | présents sur les classes et méthodes de la logique |

## 6. Comparaison avec Claude Code

| | Claude Code | GitHub Copilot |
|---|---|---|
| Durée de l'essai | environ 1 h 21 | environ 30 min |
| Coût | non affiché (abonnement Claude Pro, limite non atteinte) | 19,3 crédits, soit environ 10 % du quota mensuel de l'offre étudiante |
| Taille du code | 28 fichiers, 2 376 lignes | 15 fichiers, 1 578 lignes |
| Tests de l'auteur | 36 / 36 | 36 / 36 |
| Tests de l'agent | 67 / 67 | 11 / 11 |
| Mutations détectées par l'agent | 20 sur 20 | 14 sur 16 (4 impossibles à tester) |
| Coup testable sans affichage | oui | non |
| Scénarios joués à la main | 10 bons, 1 échec | 9 bons, 1 en partie, 1 échec |
| Défaut trouvé en jouant | couper la musique fige le jeu | aucun son ; jeu très lent |

En clair : Copilot va presque trois fois plus vite et livre un jeu qui obtient le même score aux tests de l'auteur. Mais ce score cache des différences énormes. Ses tests sont six fois moins nombreux, le cœur du jeu n'est pas testable, et le jeu est muet et lent. Par conséquent, la vitesse de génération ne dit rien de la qualité : il faut regarder les tests, le code et jouer. Nous l'avions déjà vu avec Claude Code, et Copilot le confirme.

## 7. Ce qu'il faut corriger avant les essais officiels

- CA-17 : écrire dans les scénarios qu'il faut faire un échange raté pour entendre le son d'erreur, et vérifier que l'image des boutons change à chaque clic.
- Jouabilité : ajouter un critère ou une mesure de durée (par exemple : le temps d'un remplissage complet). Sinon, un jeu très lent passe tous les critères.
- EQ-06 : c'est cette exigence qui rend le multiplicateur et les réactions en chaîne testables. Nous proposons de la passer en « obligatoire », ou au moins de lui donner du poids dans la grille d'évaluation.
- Grille d'évaluation : décider comment compter une mutation « impossible à tester » parce que le code est dans l'affichage.
- Application Copilot : penser à choisir « Current checkout », sinon l'outil travaille sur une copie de `main` (voir le journal).

## 8. Comment refaire la mesure

Le script `verification-essai-blanc-A/lancer-jvmTest-officiel.ps1` est celui de Claude Code, avec seulement trois changements : le nom de la branche, le dossier temporaire et le nombre de tests annoncé par l'agent. Ça confirme qu'un seul script peut servir pour les cinq outils, et donc que tout le monde mesure de la même façon.

Le script des mutations (`pre-controle/mut_copilot.py`) réutilise les bouchons du dossier `experimentations/claude-code/verification-essai-blanc-A/pre-controle/` (une fausse classe `Point` et un faux `kotlin.test`, qui permettent de compiler la logique sans KorGE).
