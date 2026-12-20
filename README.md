# Programmation IA agentique : vers le développement facile de systèmes

Projet de M2 MIAGE ACSI 2026-2027 (IDMC, Université de Lorraine), encadré par M. Tabbone : les possibilités et les limites des outils de développement agentique.

Équipe : Abdullah Ali · Salmane Chahidi · Victor Nervy Irazigama

## Le projet en bref

Développer avec un agent IA va beaucoup plus vite, c'est notre point de départ. La vraie question est ailleurs : au-delà du gain de temps sur l'écriture du code, les agents réduisent-ils le coût global d'un logiciel, en comptant le cahier des charges, les tests, la maintenance et les compétences du développeur ?

Pour y répondre :

1. Nous avons pris une application codée à la main par un autre développeur : Candy Crush Clone de TobseF (Kotlin, moteur de jeu KorGE 3.4.0, 36 tests écrits par l'auteur).
2. Nous l'avons fait réécrire par quatre outils, à partir du même cahier des charges et du même projet de départ : Claude Code, GitHub Copilot, Google Antigravity et OpenAI Codex.
3. Chaque outil a passé trois stratégies (A : tout le cahier des charges en un prompt, B : prompts progressifs, C : corrections successives), puis deux tests de maintenance (M-1 : ajouter un niveau, M-2 : retrouver un bug caché).
4. Chaque version est mesurée avec la même grille : tests de l'auteur, scénarios joués à la main, robustesse, maintenabilité, testabilité (mutations), jouabilité, maintenance, effort humain et coût.

JetBrains (AI Assistant, Junie) faisait partie de la liste de départ. Il a été retiré en décembre 2026 : l'offre IA gratuite ne donne que 3 crédits par mois, trop peu pour un seul essai complet.

## Où en est le projet (20 décembre 2026)

Les vingt essais officiels (4 outils × A, B, C, M-1, M-2) sont faits, du 16 au 20 décembre 2026, et le rapport est à jour.

| Essai | Claude Code | GitHub Copilot | Antigravity | Codex |
|---|---|---|---|---|
| A : tests de l'auteur | 36 / 36 | 0 / 36 (ne compilent pas) | 36 / 36 | 36 / 36 |
| A : partie jouée à la main | aucun défaut | jouable, sans musique, lent | aucun défaut gênant | injouable (rendu provisoire) |
| B : tests de l'auteur à la fin | 36 / 36 dès B-4 | 36 / 36 à la dernière relance | 36 / 36 dès B-4 | 33 / 36, fenêtre vide |
| C : problèmes corrigés | 1 sur 1 | 5 sur 5 | 2 sur 2 | 3 sur 8, ne compile plus |
| M-1 : deuxième niveau | réussi | réussi | réussi | réussi |
| M-2 : bug caché | trouvé | trouvé | trouvé | trouvé, mais son test échoue |

Écart au protocole : les essais officiels ont été pilotés par un agent sur le PC d'Abdullah, avec les prompts copiés tels quels ; le temps actif humain n'a donc pas été mesuré. Détails dans le rapport, partie 5.12.

Restent optionnels : M-3 (changer une règle du jeu) et X-1 (un outil relit le code d'un autre).

## Organisation du dépôt

```
.
├── application-reference/      Candy Crush Clone de TobseF, corrigé (voir CORRECTIONS.md)
├── cahier-des-charges/
│   ├── 1-pour-les-outils/      Cahier des charges (Word et texte) et schémas : identique pour tous les outils
│   └── 2-equipe-seulement/     Prompts, note équipe, décisions : jamais donnés aux outils
├── experimentations/           Protocole, modèle de journal, un dossier par outil
│   ├── claude-code/            Essais à blanc et officiel/ (A, B, C, M1, M2)
│   ├── github-copilot/         Idem
│   ├── gemini/                 Antigravity (successeur de Gemini CLI)
│   ├── chatgpt/                Codex
│   ├── codex/                  Tentatives officielles annulées de Codex
│   └── officiel-scripts/       Scripts qui ont lancé et suivi les essais officiels
├── evaluation/                 Grille d'évaluation et resultats.csv (tous les essais)
└── docs/
    ├── rapport/                Rapport-Programmation-IA-agentique.docx (version unique) et son plan
    ├── bibliographie/          Références
    └── reunions/               Comptes rendus
```

Dans chaque dossier officiel/A, le fichier jeu-manuel.md note ce qu'a donné la partie jouée à la main.

## Les branches

| Branche | Contenu |
|---|---|
| main | Ce qui est validé : rapport, résultats, journaux, application de référence |
| socle | Projet de départ commun à tous les essais (configuration KorGE, ressources, cahier des charges), sans historique commun avec main |
| officiel/&lt;outil&gt;-&lt;essai&gt; | Code produit lors des essais officiels (outil : claude-code, copilot, antigravity, codex ; essai : A, B, C, M1, M2) |
| exp/…, gemini-hydrogen | Essais à blanc de novembre et décembre 2026 (ne comptent pas dans les résultats) |
| docs/… | Journaux et vérifications avant leur fusion dans main |

## Règles

- Le code de l'IA est committé tel quel, nos corrections dans des commits séparés. C'est ce qui permet de mesurer notre propre apport.
- L'outil ne committe jamais lui-même.
- Chaque essai a son journal dans experimentations/.
- Les tests de l'auteur ne sont jamais montrés aux outils : ils ne sont ajoutés qu'après l'essai, pour mesurer le résultat.

## Crédits

L'application de référence est Candy Crush Clone de Tobse Fritz ([TobseF/Candy-Crush-Clone](https://github.com/TobseF/Candy-Crush-Clone)), sous licence MIT pour le code. Les images, sons, musiques et polices ont leurs propres licences, indiquées dans le README de l'auteur.
