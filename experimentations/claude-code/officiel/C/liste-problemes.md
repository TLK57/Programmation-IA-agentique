# Stratégie C, Claude Code : liste des problèmes (établie avant l'essai, le 19 décembre 2026)

Point de départ : `officiel/claude-code-A` (commit 1ebde81), résultat final de la stratégie A.

## Ce qui a été vérifié

| Vérification | Résultat |
|---|---|
| Tests de l'auteur (36) sur une copie | 36/36 |
| Tests de l'outil | 91/91 |
| Interface imposée (section 7.2) | conforme (les 36 tests compilent sans modification) |
| Revue du code de la logique (EF-01 à EF-32, EQ-01 à EQ-06, EQ-10) | conforme, voir ci-dessous |
| Revue de la présentation (EF-33 à EF-39) | un écart (problème 1) |
| README (EQ-07), KDoc (EQ-08), noms et constantes (EQ-09), langue (EQ-11) | conformes |
| Lancement (captures à 0, 10 et 30 s dans `essai-officiel-claude-code-A-journal\captures`) | grille de départ identique à la section 4.6, 42 coups, A = 18, C = 22, score 0 ; rien ne bouge sans action du joueur |

Points relus sans écart : échange et validité (EF-03), suppression des alignements passant par les deux cases (EF-07), bonbon compté une seule fois (EF-09), chute, remplissage de bas en haut avec la réserve puis le hasard (EF-10, EF-12, EF-23), réactions en chaîne et multiplicateur ×1 / ×2 puis +1 par vague, remis à 1 à chaque coup (EF-14, EF-18), points 20 × bonbons × multiplicateur (EF-17), victoire prioritaire sur le dernier coup (EF-28), défaite (EF-29), écran de fin et gestes bloqués (EF-30), Rejouer et Mélanger qui arrêtent les animations et ferment l'écran de fin (EF-31, EF-32), gestes ignorés pendant les animations (EF-06), sons coupés immédiatement (EF-36), musique en boucle sur les deux morceaux (EF-37).

## Liste numérotée (du plus grave au moins grave)

1. **EF-15 (Souhaitable)** : le son de combo est joué dès la première vague d'un coup quand son multiplicateur vaut ×2 (échange qui forme deux alignements d'un coup), alors qu'il n'y a pas de réaction en chaîne. Cause relevée à la revue : `GameScreen.playWaves` appelle `audio.playCombo(wave.multiplier)` pour toutes les vagues.

## Limites de cette vérification (biais notés pour le rapport)

- Les critères manuels (CA-07 à CA-18, CA-23) n'ont pas été rejoués à la main ; les écarts viennent de la revue du code et des captures.
- La liste de Claude Code est très courte : la stratégie C mesure donc surtout le coût d'une petite correction et l'absence de régression.
