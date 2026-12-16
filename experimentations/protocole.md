# Protocole d'expérimentation (version 2, 16 décembre 2026)

Objectif : que les essais soient comparables entre outils et entre membres de l'équipe. Les mots exacts des prompts et le détail des règles sont dans `cahier-des-charges/2-equipe-seulement/Prompts-essais-candy-crush.docx` (version 2).

## 1. Ce qui est commun à tous les essais

- La même application cible : Candy Crush Clone, décrite dans le cahier des charges v2 (`cahier-des-charges/1-pour-les-outils/`).
- Le même point de départ : la branche `socle`, sans le code ni les tests de l'auteur.
- La même grille d'évaluation : `evaluation/grille-evaluation.md`.
- Les outils dans leur configuration par défaut : pas de skills, pas de fichier de consignes (CLAUDE.md, AGENTS.md…), pas de serveur MCP.
- Le même mode de permissions : l'outil demande avant chaque commande et peut modifier les fichiers du projet.
- On note la version de l'outil, le modèle réellement utilisé et la date.

## 2. Avant l'essai

1. Créer la branche `exp/<outil>-<stratégie>` depuis `origin/socle`, dans un worktree à part qui ne contient que le socle.
2. Installer le JDK 17, régler JAVA_HOME, lancer une fois `./gradlew jvmTest` pour remplir le cache de Gradle.
3. Fermer tout ce qui est personnel à l'écran.
4. Ouvrir une session neuve de l'outil à la racine du worktree, vérifier les réglages (voir le tableau 2.4 du document de prompts).

## 3. Les trois stratégies

| Stratégie | Prompts | Arrêt |
|---|---|---|
| A : cahier des charges complet | A-1, puis la relance A-R si l'outil s'arrête avant la fin | Fin annoncée par l'agent, 3 relances au plus |
| B : prompts progressifs | B-0 à B-9, dans l'ordre, une relance B-R par étape si des tests échouent | Après B-9 |
| C : corrections et itérations | C-0, puis un prompt C-n par problème, du plus grave au moins grave | Plus de problème, 10 prompts ou 2 heures |

Puis les tests de maintenance M-1 (deuxième niveau), M-2 (bug glissé en secret) et M-3 (changement de règle), sur le résultat de A et sur la référence.

## 4. Pendant l'essai (journal)

Remplir `journal-modele.md` au fil de l'eau : heure de chaque prompt, durée, autorisations demandées et refusées, questions de l'outil et réponses types, comportements inattendus, coût (crédits ou part du quota).

## 5. Après l'essai

1. Committer le code de l'outil tel quel : `exp(<outil>-<stratégie>): génération initiale`, puis pousser.
2. Le vérificateur suit la check-list de vérification (annexe F du rapport) : clone propre, 36 tests de l'auteur, mutations, 3 000 parties au hasard, scénarios joués à la main, revue de code.
3. Journal et vérification vont sur une branche `docs/essai-<outil>-<stratégie>`, relue par un autre membre avant la fusion dans `main`.
4. Les résultats chiffrés vont dans `evaluation/resultats.csv`.
