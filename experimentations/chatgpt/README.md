# OpenAI Codex

Mené par Victor (ChatGPT Plus, extension Codex de VS Code). Vérifié par Abdullah.

| Essai | Branche | Statut |
|---|---|---|
| Essai à blanc A, 1er essai (25 nov. 2026) | exp/chatgpt-A | Journal : journal-A.md. Ne compile pas : confirmé le 16 déc. (texte mal refermé dans LevelData.kt) |
| Essai à blanc A, 2e essai (8 déc. 2026) | exp/chatgpt-A2 | 1 prompt, 417 lignes. Journal : journal-A2.md (reconstitué). Ne compile pas : vérifié le 16 déc. |

Point d'attention pour les essais officiels : le bac à sable de Codex coupe le réseau, donc Gradle ne peut pas télécharger KorGE pendant l'essai. Lancer une fois `./gradlew jvmTest` dans le worktree avant l'essai pour remplir le cache.
