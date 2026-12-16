# OpenAI Codex

Mené par Victor (ChatGPT Plus, extension Codex de VS Code). Vérifié par Abdullah.

| Essai | Branche | Statut |
|---|---|---|
| Essai à blanc A, 1er essai (25 nov. 2026) | exp/chatgpt-A | Journal : journal-A.md. Ne compile pas (environ 60 erreurs, d'après le journal). Recompilation de contrôle à faire |
| Essai à blanc A, 2e essai (8 déc. 2026) | exp/chatgpt-A2 | 1 prompt, 417 lignes. Journal à écrire, vérification à faire |

Point d'attention pour les essais officiels : le bac à sable de Codex coupe le réseau, donc Gradle ne peut pas télécharger KorGE pendant l'essai. Lancer une fois `./gradlew jvmTest` dans le worktree avant l'essai pour remplir le cache.
