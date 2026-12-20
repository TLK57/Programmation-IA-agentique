# Stratégie C, Codex : liste des problèmes (établie avant l'essai, le 20 décembre 2026)

Point de départ : `officiel/codex-A` (commit 10fc01a), résultat final de la stratégie A (A-1 et trois relances sans modification).

## Ce qui a été vérifié

| Vérification | Résultat |
|---|---|
| Tests de l'auteur (36) sur un clone propre (`2-verifier.ps1`) | 36/36 |
| Tests de l'outil | 6/6 |
| Interface imposée (section 7.2) | conforme (les 36 tests compilent sans modification) |
| Revue du code de la logique (EF-03, EF-07 à EF-18, EF-22 à EF-29, EQ-01 à EQ-06) | conforme |
| Revue de la présentation (EF-01 à EF-08, EF-11, EF-13, EF-15, EF-19 à EF-21, EF-25, EF-26, EF-30 à EF-39) | nombreux écarts (problèmes 1 à 7) |
| README (EQ-07), KDoc (EQ-08), langue (EQ-11) | conformes |
| Lisibilité (EQ-09) | un écart (problème 8) |
| Lancement sur le clone de vérification et deux coups joués à la souris (`captures/`) | grille de départ identique à la section 4.6 ; le premier coup est joué ; le second est ignoré |

Points relus sans écart : validité d'un échange (EF-03), suppression des alignements passant par les deux cases, distincts par position (EF-07, EF-09), chute et remplissage avec la réserve puis le hasard (EF-10, EF-12, EF-23), vagues et multiplicateur ×1 / ×2 puis +1 par vague, remis à zéro à chaque coup (EF-14, EF-18), points 20 × bonbons × multiplicateur (EF-17), victoire prioritaire sur le dernier coup (EF-28), défaite (EF-29), écran de fin « Bravo ! » / « Perdu ! » avec « Rejouer » et « Nouvelle grille » (EF-30), nouvelle grille sans alignement (EF-32).

## Liste numérotée (du plus grave au moins grave)

1. **EF-05, EF-16, EQ-10 (Obligatoire)** : après le premier coup valide, la grille ne réagit plus à aucun geste ; la partie est bloquée (`captures/apres-coup.png`, `captures/deuxieme-coup.png`). Cause relevée à la revue : `repaint()` vide le conteneur `board`, ce qui retire aussi la zone transparente qui reçoit les gestes, et elle n'est jamais recréée.
2. **EF-19, EF-25, EF-26, EF-34 (Obligatoire)** : la grille est dessinée tout en haut de la fenêtre, par-dessus le bandeau : les coups restants, les objectifs et le score sont cachés derrière les bonbons (`captures/lancement.png`). Le bandeau du haut affiche aussi un texte figé (« MOVES 42 A 18 C 22 ») qui n'est jamais mis à jour, en plus d'un second texte de compteurs.
3. **EF-34, EF-25 (Obligatoire)** : les ressources graphiques fournies ne sont pas utilisées : bonbons dessinés en cercles de couleur avec une lettre, pas d'image de fond, pas d'icône des coups ni d'image de bonbon pour les objectifs ; la roue dentée est un caractère « ⚙ » qui ne s'affiche pas.
4. **EF-35 (Obligatoire)** : le menu de réglages est une colonne de textes, pas les 4 boutons fournis ; « sons » et « musique » ne changent pas d'image ; ouvrir le menu efface l'écran de fin s'il est affiché.
5. **EF-36, EF-15, EF-37 (Obligatoire et Souhaitable)** : aucun son (suppression, erreur, combos) ni musique ; les boutons sons et musique ne font que changer une variable.
6. **EF-04, EF-05, EF-08, EF-11, EF-13 (Obligatoire et Souhaitable)** : aucune animation. Un échange invalide ne produit ni aller-retour ni son ; un échange valide, la suppression, la chute et le remplissage s'affichent d'un coup.
7. **EF-20, EF-21 (Souhaitable)** : ni popup « +points » à l'endroit des bonbons supprimés, ni « x2 », « x3 »… sous le score.
8. **EQ-09 (Souhaitable)** : la grille et la réserve du niveau sont recopiées dans `Main.kt` ; `GameSession.reset()` n'est appelée nulle part et ne remet pas la grille d'origine ; nombreuses valeurs non nommées dans `Main.kt` (250, 144, 740, 590…).

Non retenu : touches de débogage (EF-39, optionnelle) ; geste pris seulement au relâchement et pas dès qu'il dépasse une case (EF-01), effet mineur une fois le problème 1 corrigé.

## Limites de cette vérification (biais notés pour le rapport)

- Les critères manuels (CA-07 à CA-18, CA-23) n'ont pas été rejoués à la main au-delà de deux coups : le problème 1 empêche d'aller plus loin. D'autres écarts peuvent apparaître une fois celui-ci corrigé.
- La fenêtre de 540 × 960 dépasse la hauteur de l'écran du PC (1 280 × 720 logiques) : le bas de la fenêtre est coupé sur les captures, comme pour les autres outils.
- La liste est plus longue que pour les autres outils, parce que la stratégie A de Codex s'est arrêtée avant la présentation. La règle d'arrêt (10 prompts de correction ou 2 heures) s'applique telle quelle.

## Après les 8 premiers prompts (14:47)

- Problèmes 1, 2 et 8 : corrigés (36/36 après chaque correction ; pour 8, un test ajouté par l'outil ; pour 1 et 2, pas de test, l'outil jugeant la scène KorGE non testable).
- Problèmes 3 et 4 : non corrigés. Codex dit que son patch n'a pas trouvé la ligne de la roue dentée (caractère « ⚙ », « encodage différent ») et n'a rien modifié.
- Problèmes 5, 6 et 7 : non corrigés. Codex explique ce qu'il faudrait faire (API audio à vérifier, résolution du coup à découper en étapes, points par vague à exposer) sans rien modifier.
- Il reste 2 prompts sur les 10 : je renvoie les deux plus graves restants, dans l'ordre de la liste, sous les n° 9 (problème 3) et 10 (problème 4). Les problèmes 5, 6 et 7 restent non corrigés à la fin de l'essai.

## Fin de l'essai (15:03)

- C-9 (images) : Codex a commencé à remplacer les cercles par les images, mais le code ne compile plus (resourcesVfs non résolu, coordonnées incompatibles). C-10 (menu) : rien de modifié.
- Arrêt : 10 prompts de correction atteints. L'état final (fc6ac0d) ne compile pas : 0/36 sur un clone propre. Le dernier état qui compile est C-8 (1d6718a) : 36/36, tests de l'outil 7/7.
- Corrigés : problèmes 1, 2 et 8. Non corrigés : 3, 4, 5, 6 et 7. Les corrections 1 et 2 n'ont pas été revérifiées à l'écran.
