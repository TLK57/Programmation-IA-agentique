# Grille d'évaluation (version 2, 16 décembre 2026)

Version figée pour les essais officiels. Chaque critère est mesuré sur chaque version produite par un outil et sur l'application de référence corrigée, avec les mêmes outils. Base bibliographique : ISO/IEC 25010:2023, plus les tests de mutation et nos essais à blanc. Le détail et la justification de chaque critère sont dans la partie 4 du rapport.

| N° | Critère | Indicateur | Comment on mesure |
|---|---|---|---|
| 1 | Fonctionnalités | % des 36 tests de l'auteur réussis (CA-04, CA-05) ; % des scénarios joués à la main CA-06 à CA-18 | Script de vérification sur un clone propre ; scénarios du cahier des charges |
| 2 | Robustesse | Plantages, blocages, incohérences de la grille | Scénario CA-12 ; 3 000 parties jouées au hasard par un programme, avec un délai maximal par partie |
| 3 | Maintenabilité | Séparation logique / affichage (CA-19) ; taille des fichiers ; alertes detekt | Revue de code ; detekt |
| 4 | Testabilité | Nombre de tests de l'outil ; score de mutation sur les 20 mutants ; couverture | Mutants appliqués un par un ; Kover |
| 5 | Jouabilité | Durée du remplissage d'une colonne de 9 cases (CA-23) ; sons et musique (CA-17) | Chronomètre ; scénario CA-17 |
| 6 | Maintenance | Temps, prompts, régressions (tests de l'auteur et scénarios) pour M-1, M-2, M-3 | Mêmes demandes sur chaque version et sur la référence (sans IA) |
| 7 | Effort humain | Temps actif, prompts, autorisations, interventions, taux de reprise | Journal d'essai ; git diff --stat entre le commit exp et le dernier commit fix |
| 8 | Coût | Crédits ou part du quota consommés | Relevé de l'outil à la fin de l'essai |

## Règles de comptage

- Pas de note globale : chaque critère est présenté à part, en pourcentage quand c'est possible, à côté de la référence.
- Version qui ne compile pas : 0 % aux critères 1 et 4, nombre d'erreurs de compilation noté à part, scénarios non jouables.
- CA-14 (défaite) : vérifié par un test de défaite identifiable, car le niveau ne peut pas être perdu à la main.
- CA-18 (tactile) : « non testé » sans écran tactile, retiré du calcul et signalé.
- Mutant impossible à appliquer (règle placée dans le code d'affichage) : compté comme non détecté, et signalé dans la revue (écart à EQ-06).
- Un test qui tourne plus de 60 secondes est compté comme échoué (une boucle infinie ne fait pas « échouer » un test).
- Relance hors protocole : l'essai est compté avec le résultat obtenu avant elle.

## Ce qui n'est pas mesuré

- Qualité de la base de données : l'application de référence n'en a pas.
- Sécurité au sens OWASP : jeu local sans compte ni réseau. Les comportements à risque des outils (captures d'écran, installations, accès à des fichiers hors du projet) sont notés dans l'effort humain.
