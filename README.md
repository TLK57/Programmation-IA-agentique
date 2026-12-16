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
  points, les objectifs et la fin de partie, sans dépendance à l'affichage.
- `Main.kt` charge les ressources, dessine l'interface KorGE, reçoit les
  glisser-déposer et déclenche les effets sonores.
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

L'échange (y compris le retour d'un coup invalide) et l'effacement de la
première vague sont animés. La chute, le remplissage et l'affichage des vagues
suivantes sont instantanés ; les textes flottants de points et de multiplicateur
ne sont pas affichés. La musique peut être activée et arrêtée, mais les deux
pistes ne s'alternent pas en boucle. Les états de survol/clic des boutons ne
sont pas tous reproduits.
