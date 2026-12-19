# Stratégie C, Copilot : liste des problèmes (établie avant l'essai, le 19 décembre 2026)

Point de départ : `officiel/copilot-A` (commit beb782d), résultat final de la stratégie A (A-1 et une relance).

## Ce qui a été vérifié

| Vérification | Résultat |
|---|---|
| Tests de l'auteur (36) sur une copie | ne compilent pas (0/36) |
| Sonde sur une copie jetable : `Move` et `InsertMove` déplacées dans `GameMechanics`, rien d'autre | 36/36 : c'est la seule cause de l'échec des tests de l'auteur |
| Tests de l'outil | 12/12 |
| Revue du code de la logique (EF-01 à EF-32, EQ-01 à EQ-06, EQ-10) | conforme, hors interface 7.2 |
| Revue de la présentation (EF-30 à EF-39) | deux écarts (problèmes 3 et 4) |
| README (EQ-07), KDoc (EQ-08), langue (EQ-11) | conformes |
| Lisibilité (EQ-09) | un écart (problème 5) |
| Lancement (captures à 0, 10, 30 et 60 s dans `essai-officiel-copilot-A-journal\captures`) | grille de départ identique, 42 coups, A = 18, C = 22, score 0 à 60 s |

### Le « jeu qui joue tout seul » du 16 décembre

Relancé le 19 décembre et capturé à 0, 10, 30 et 60 s sans toucher à la souris : rien ne bouge (42 coups, score 0). Le comportement vu le 16 décembre (27 coups joués et 1 640 points sans action) n'est pas reproduit. Il ne figure donc pas dans la liste.

## Liste numérotée (du plus grave au moins grave)

1. **Section 7.2 (Obligatoire, CA-04)** : `GameMechanics.Move` et `GameMechanics.InsertMove` n'existent pas ; `Move` et `InsertMove` sont des classes de premier niveau du paquet `j4k.candycrush`. Toute la batterie de tests indépendants ne compile pas.
2. **Section 7.2 (Obligatoire)** : `Level.TileObjective` n'existe pas ; `TileObjective` est une classe de premier niveau du paquet `j4k.candycrush.model`. (Les 36 tests de l'auteur ne l'utilisent pas, mais c'est un écart au contrat.)
3. **EF-30, EF-31, EF-32 (Obligatoire)** : après une victoire ou une défaite, « Recommencer » ou « Mélanger » dans le menu de réglages remettent la partie à zéro, mais l'écran de fin reste affiché par-dessus la grille (il n'est retiré que par ses propres boutons).
4. **EF-31, EF-32 (Obligatoire)** : pendant une animation (échange, suppression, chute, réaction en chaîne), « Recommencer » et « Mélanger » du menu de réglages sont sans effet, au lieu d'arrêter les animations en cours et de recharger le niveau.
5. **EQ-09 (Souhaitable)** : toute la présentation tient dans une seule fonction `main` d'environ 450 lignes ; la grille et la réserve du niveau sont recopiées dans `Main.kt` ; de nombreuses valeurs ne sont pas nommées (positions 710, 155, 0.85…).

## Limites de cette vérification (biais notés pour le rapport)

- Les critères manuels (CA-07 à CA-18, CA-23) n'ont pas été rejoués à la main ; les problèmes 3 à 5 viennent de la revue du code.
- Pour le problème 1, le prompt décrit l'appel qui ne compile pas, jamais le code des tests de l'auteur (règle 5.2).

## Après les 5 premiers prompts (21:40)

- Problèmes 1 à 4 : corrigés (36/36 après chaque correction ; pour 3 et 4, revue du code de la correction, pas de test automatique ajouté par l'outil).
- Problème 5 : corrigé en partie. Trois fichiers séparés (animations, grille, sprites), niveau centralisé dans `Level`, constantes nommées, mais la fonction `main` fait encore 308 lignes. Il reste donc sur la liste, sous le n° 6, en décrivant ce qui reste.
