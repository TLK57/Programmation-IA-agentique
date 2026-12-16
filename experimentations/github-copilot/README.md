# github-copilot

Installation, configuration et journaux d'essais pour cet outil. C'est Abdullah qui a fait l'essai à blanc Copilot, parce que Salmane n'avait pas encore d'accès à Copilot (la répartition pour les essais officiels reste à confirmer en équipe).

- Version testée : application de bureau GitHub Copilot pour Windows (essai à blanc du 26 novembre 2026)
- Modèle utilisé : « Default », car l'offre étudiante ne permet pas de choisir le modèle ; l'application affichait en fin de session « Copilot Fusion · gpt-6-luna »
- Offre (gratuite / étudiante / payante) : étudiante, Copilot Student via GitHub Education, 200 crédits IA par mois

## Configuration pour les essais

| Réglage | Valeur |
|---|---|
| Lancement | application GitHub Copilot, session « This computer », dossier de l'essai |
| Où travailler | « Current checkout » (le défaut « New worktree » part de `main`, voir plus bas) |
| Mode | Interactive (défaut) |
| Tool permissions | Always ask (le défaut est « Approve all »), puis écriture des fichiers autorisée pour la session au premier fichier de code |
| Modèle, Copilot Fusion | Default ; Fusion désactivé au départ |
| MCP, plugins | aucun MCP ; plugin autoimprove coupé à la main (il est activé par défaut) ; browser-use et computer-use coupés |
| Fichier d'instructions | aucun (ni `.github/copilot-instructions.md`, ni `AGENTS.md`) |
| Java | `JAVA_HOME` sur le JDK 17, à vérifier dans l'outil avant de coller le prompt |

Il ne faut pas oublier le gros piège de cette application. Par défaut, elle crée sa propre copie du projet à partir de la branche `main`, et pas à partir du dossier choisi. Or `main` contient les documents réservés à l'équipe (`cahier-des-charges/2-equipe-seulement/`), que l'outil ne doit jamais lire. Lors de l'essai à blanc, nous avons dû arrêter une première tentative pour cette raison. Il faut donc cliquer sur « New worktree » sous la zone de saisie et choisir « Current checkout » avant d'envoyer le prompt.

Autre point à surveiller : le coût. Un essai en stratégie A a coûté 19,3 crédits, soit environ 10 % du quota mensuel. Les stratégies B et C demandent plus de prompts, donc il vaut mieux les lancer en début de mois, quand le quota est plein.

## Essais

| Date | Essai | Statut | Fichiers |
|---|---|---|---|
| 26 novembre 2026 | Candy Crush Clone, stratégie A | essai à blanc (rodage), hors résultats | `journal-essai-blanc-A.md`, code sur la branche `exp/copilot-A` |
| 30 novembre 2026 | Vérification de l'essai à blanc | faite | `verification-essai-blanc-A.md`, scripts dans `verification-essai-blanc-A/` |

En clair, pour l'essai à blanc : 36 tests de l'auteur sur 36 réussis et 11 tests de l'agent sur 11, en 30 minutes seulement. Mais le jeu est muet, très lent, et le calcul du multiplicateur et des réactions en chaîne ne peut pas être testé, car il est écrit dans le code de l'affichage. L'essai officiel sera refait quand le socle, le cahier des charges et les prompts seront figés.
