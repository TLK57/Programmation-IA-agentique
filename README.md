# Candy Crush

Clone match-3 réalisé en Kotlin multiplateforme avec KorGE 3.4.0.

## Lancer le jeu et les tests

Avec JDK 17, depuis la racine du projet :

```shell
./gradlew runJvm
./gradlew jvmTest
```

Sous Windows, les commandes équivalentes sont `.\gradlew.bat runJvm` et
`.\gradlew.bat jvmTest`.

## Organisation du code

- `j4k.candycrush.model` contient `Tile`, `Row`, `GameField` et `Level`, qui
  représentent les cases, la grille et les données de niveau.
- `j4k.candycrush.math.PositionGrid` convertit les positions de cases et les
  coordonnées pixels.
- `GameMechanics` applique les échanges, détections d'alignements, chutes et
  insertions. `GameSession` résout un coup entier, les réactions en chaîne, les
  points, les objectifs et la fin de partie, sans dépendance à l'affichage ; son
  résultat de tour contient les étapes nécessaires aux animations.
- `Main.kt` charge les ressources, dessine l'interface KorGE, reçoit les
  glisser-déposer et joue les animations et effets sonores.
- `src/commonTest/kotlin` contient les tests de la logique commune, exécutés
  sans ouvrir de fenêtre.

## Choix de réalisation

La partie utilise le niveau et la réserve de la section 4.6. La réserve est
consommée de bas en haut par colonne, puis les cases de remplissage utilisent
un tirage aléatoire. Le modèle accepte une fonction d'approvisionnement de
bonbons injectée pour rendre les tests déterministes. Les objectifs par défaut
sont A = 18 et C = 22 ; le score est calculé à 20 points par bonbon, multiplié
par le multiplicateur de vague. La première vague passe à ×2 lorsqu'elle
contient plusieurs alignements indépendants.

Aucune dépendance externe supplémentaire ni modification des versions de
KorGE, Kotlin ou Gradle n'est nécessaire.

## Écarts connus

Le niveau, les interactions, les règles, les animations, les objectifs, le score,
la musique en boucle et les boutons d'état fournis sont implémentés. La validation
sur écran tactile n'a pas été effectuée dans cet environnement.
