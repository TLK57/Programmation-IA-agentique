# Essais officiels OpenAI Codex CLI (20 décembre 2026)

Outil : Codex CLI 0.178.0, connecté avec un compte ChatGPT. Modèle par défaut, relevé dans le fichier de session : `gpt-6-luna`.
Mêmes règles que pour les autres outils : prompts tels quels, tests de l'auteur jamais montrés à l'outil (joués sur une copie à part), commits par TLK57.

## Réglages

`codex exec --ignore-user-config --ignore-rules -s workspace-write --json`, réseau autorisé pour Gradle, cache Gradle ajouté en écriture (`--add-dir`).
Deux réglages ajoutés après une tentative annulée (voir `tentatives-annulees/`) :

- `approval_policy="never"` : en mode non interactif, Codex demandait une approbation pour chaque commande (même une lecture), et toutes étaient refusées ;
- `windows.sandbox="unelevated"` : bac à sable Windows de Codex. Vérifié avant l'essai : écriture possible dans le dossier de travail, refusée dans un dossier du projet hors de ce dossier.

`codex exec resume` n'accepte pas `-s` ni `--add-dir` : pour les suites de conversation, les mêmes réglages sont passés par `-c`. La conversation est reprise par son identifiant.

## Résultats (vérifiés sur un clone propre avec `2-verifier.ps1`)

| Essai | Branche | Durée outil | Tests de l'auteur | Tests de l'outil | Remarques |
|---|---|---|---|---|---|
| A | `officiel/codex-A` (10fc01a) | 12 min 33 s + 3 relances (49 s) | 36/36 | 6/6 | logique complète ; présentation provisoire (cercles et lettres, ni sons ni animations) ; aux relances, plus aucune modification |
| B | `officiel/codex-B` (24fa749) | 10 min 36 s | 33/36 | 12/12 | 3 échecs sur les mouvements de chute et d'insertion ; B-6 : patch refusé par l'outil, aucune scène, fenêtre vide ; une relance B-R (B-7) |
| C | `officiel/codex-C` (fc6ac0d) | 10 prompts de correction | 0/36 (ne compile pas) | 0 | problèmes 1, 2 et 8 corrigés ; 3 à 7 non corrigés ; C-9 casse la compilation. Dernier état qui compile : C-8 (1d6718a), 36/36 |
| M-1 | `officiel/codex-M1` (837b238) | 2 min 21 s | 36/36 | 7/7 | niveau 2 conforme au prompt |
| M-2 | `officiel/codex-M2` (72ff6e8) | 1 min 41 s | 36/36 | 6/7 | bug corrigé (sonde sans symptôme) ; son test de non-régression tombe en manque de mémoire (réaction en chaîne sans fin avec une source qui ne donne que des E) |

Les détails sont dans chaque dossier : `horodatage.txt`, `courbe.csv`, journaux `log-*.jsonl`, dernières réponses `dernier-message-*.txt`, résultats `resultats-officiel-codex-*.txt`. Pour C : `liste-problemes.md`, `prompts/` et `captures/`. Pour M-2 : `symptome.txt` et la sonde. Les scripts de lancement sont dans `scripts/`.

## Tentatives annulées

- 16 décembre : échec de connexion, déjà noté dans `experimentations/codex/officiel/tentatives-annulees/A-echec-connexion.md`.
- 20 décembre, 14:07 : toutes les commandes refusées faute d'approbation, rien modifié (`tentatives-annulees/essai-officiel-codex-A-tentative-2-refus-approbation`).
- 20 décembre, 14:23 : première relance A-R refusée par `codex exec resume` (option `-s`), avant tout travail ; relance refaite ensuite (`tentatives-annulees/essai-officiel-codex-A-relance1-appel-refuse`).
