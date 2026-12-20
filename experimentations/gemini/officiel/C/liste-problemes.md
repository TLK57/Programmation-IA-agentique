# Stratégie C, Antigravity : liste des problèmes (établie avant l'essai, le 20 décembre 2026)

Point de départ : `officiel/antigravity-A` (commit 9d5e621), résultat final de la stratégie A.

## Ce qui a été vérifié

| Vérification | Résultat |
|---|---|
| Tests de l'auteur (36) sur une copie | 36/36 (résultats de l'essai A) |
| Tests de l'outil | 17/17 |
| Interface imposée (section 7.2) | conforme (les 36 tests compilent sans modification) |
| Configuration Gradle et ressources | inchangées depuis le socle (`git diff 208681d`) |
| Revue du code de la logique (EF-01 à EF-32, EQ-01 à EQ-06, EQ-10) | conforme, voir ci-dessous |
| Revue de la présentation (EF-33 à EF-39) et lancement | un écart (problème 1) |
| README (EQ-07), KDoc (EQ-08), noms et constantes (EQ-09), langue (EQ-11) | un écart mineur (problème 2) |
| Lancement sur une copie (`captures/lancement-00s.png`) | grille de départ identique à la section 4.6, 42 coups, A = 18, C = 22, score 0 |

Points relus sans écart : échange et validité (EF-03), aller-retour et son d'erreur (EF-04), suppression des alignements passant par les deux cases, distincts par position (EF-07, EF-09), chute et remplissage de bas en haut avec la réserve puis le hasard (EF-10, EF-12, EF-23), réactions en chaîne et multiplicateur ×1 / ×2 puis +1 par vague, remis à zéro en fin de coup et à chaque nouveau coup (EF-14, EF-18), son de suppression pour la première vague et son de combo seulement pour les vagues suivantes (EF-15, EF-36), points 20 × bonbons × multiplicateur (EF-17), popups « +points » et « xN » (EF-20, EF-21), victoire prioritaire sur le dernier coup (EF-28), défaite (EF-29), écran de fin qui bloque la grille (EF-30), Rejouer et Mélanger qui arrêtent les animations et ferment l'écran de fin (EF-31, EF-32), gestes ignorés pendant les animations (EF-06), sons coupés immédiatement (EF-36), musique en boucle sur les deux morceaux (EF-37), planche des bonbons A = 14, B = 8, C = 5, D = 10, E = 16.

## Liste numérotée (du plus grave au moins grave)

1. **EF-19 / EF-34 (Obligatoire)** : le score, centré en x = 586 avec une grande police, passe sous la roue dentée (x = 716) dès qu'il a 4 chiffres : avec 1960 points, le dernier chiffre est caché (`captures/apres-un-coup-score-1960.png`). Cause relevée à la revue : `CandyScene.SCORE_X` et l'alignement centré du texte, sans place réservée pour le bouton de réglages.
2. **EQ-09 (Souhaitable)** : `Row.copy()` est publique et n'est appelée nulle part (code mort).

## Limites de cette vérification (biais notés pour le rapport)

- Les critères manuels (CA-07 à CA-18, CA-23) n'ont pas été rejoués à la main ; les écarts viennent de la revue du code et de deux captures d'écran.
- La capture `apres-un-coup-score-1960.png` montre un coup joué juste après le lancement sans que je l'aie joué (clic sur la fenêtre au moment où elle s'est ouverte, origine non établie) ; au second lancement, sans clic, rien n'a bougé. Ce n'est donc pas compté comme un problème.
- Comme pour Claude Code, la liste est courte : la stratégie C mesure surtout le coût de petites corrections et l'absence de régression.
