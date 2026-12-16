# Programmation IA agentique : vers le développement facile de systèmes

Projet de M2 MIAGE ACSI 2026-2027 (IDMC, Université de Lorraine) : les possibilités et les limites des outils de développement agentique.

Équipe : Abdullah · Salmane · Victor

## Le projet en bref

Développer avec un agent IA va beaucoup plus vite, c'est notre point de départ. La vraie question est ailleurs : au-delà du gain de temps sur l'écriture du code, les agents réduisent-ils le coût global d'un logiciel, en comptant le cahier des charges, les tests, la maintenance et les compétences du développeur ?

Pour y répondre :

1. Nous avons pris une application codée à la main par un autre développeur : Candy Crush Clone de TobseF (Kotlin, moteur de jeu KorGE 3.4.0, 36 tests écrits par l'auteur).
2. Nous la faisons réécrire par quatre outils, à partir du même cahier des charges et du même projet de départ : Claude Code, GitHub Copilot, Google Antigravity et OpenAI Codex.
3. Chaque outil passe trois stratégies (A : tout le cahier des charges en un prompt, B : prompts progressifs, C : corrections successives), puis des tests de maintenance (ajouter un niveau, corriger un bug, changer une règle).
4. Chaque version est mesurée avec la même grille que la référence : tests de l'auteur, scénarios joués à la main, robustesse, maintenabilité, testabilité (mutations), jouabilité, maintenance, effort humain et coût.

JetBrains (AI Assistant, Junie) faisait partie de la liste de départ. Il a été retiré en décembre 2026 : l'offre IA gratuite ne donne que 3 crédits par mois, trop peu pour un seul essai complet.

## Organisation du dépôt

```
.
├── application-reference/      Candy Crush Clone de TobseF, corrigé (écarts R1 à R10 de la note équipe)
├── cahier-des-charges/
│   ├── 1-pour-les-outils/      Cahier des charges v2 (Word et texte) et schémas : identique pour tous les outils
│   └── 2-equipe-seulement/     Prompts, note équipe, décisions : jamais donnés aux outils
├── experimentations/           Protocole, modèle de journal, un dossier par outil (journaux, vérifications)
├── evaluation/                 Grille d'évaluation v2 et résultats chiffrés
└── docs/
    ├── rapport/                Rapport (Word) et son plan
    ├── bibliographie/          Références
    └── reunions/               Comptes rendus
```

## Les branches

| Branche | Contenu |
|---|---|
| main | Ce qui est validé : documents, résultats, application de référence |
| socle | Projet de départ commun à tous les essais (configuration KorGE, ressources, cahier des charges), sans historique commun avec main |
| exp/claude-code-A, exp/copilot-A, exp/chatgpt-A, exp/chatgpt-A2, gemini-hydrogen | Essais à blanc (ne comptent pas dans les résultats) |
| exp/<outil>-<stratégie> | Essais officiels, créés depuis socle à partir de janvier 2027 |

## Règles

- Le code de l'IA est committé tel quel (`exp(<outil>-<stratégie>): …`), nos corrections dans des commits séparés (`fix(…): …`). C'est ce qui permet de mesurer notre propre apport.
- L'outil ne committe jamais lui-même : c'est le membre qui mène l'essai qui committe.
- Chaque essai a son journal, et il est vérifié par un autre membre (Abdullah vérifie Victor, Salmane vérifie Abdullah, Victor vérifie Salmane).
- Les tests de l'auteur ne sont jamais montrés aux outils.

## Crédits

L'application de référence est Candy Crush Clone de Tobse Fritz ([TobseF/Candy-Crush-Clone](https://github.com/TobseF/Candy-Crush-Clone)), sous licence MIT pour le code. Les images, sons, musiques et polices ont leurs propres licences, indiquées dans le README de l'auteur.
