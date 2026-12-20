# Candy Crush Clone

## Lancement

Avec JDK 17 et le wrapper Gradle fourni :

```bash
./gradlew runJvm
./gradlew jvmTest
```

## Organisation

- `j4k.candycrush.model` contient `Tile`, `TileCell`, `Row`, `GameField` et `Level`.
- `j4k.candycrush.math.PositionGrid` convertit positions de grille et coordonnées pixels.
- `j4k.candycrush.GameMechanics` contient les règles de grille, alignement, chute et remplissage.
- `Main.kt` est le point d'entrée KorGE configuré par Gradle.
- Les tests multiplateformes se trouvent dans `src/commonTest/kotlin`.

## Choix et état d'avancement

La logique du modèle est indépendante de KorGE. Le niveau accepte une grille et une réserve en notation texte. La progression du niveau expose le score, les objectifs restants et l'issue de partie.

Le projet reste incomplet côté présentation : `Main.kt` ouvre une fenêtre sans scène de jeu. Les animations, sons, interactions, écran de fin et réglages ne sont pas réalisés. Les tests actuels vérifient les types de cases, la grille, des règles de mécanique et les compteurs de progression. Aucune dépendance externe supplémentaire n'a été ajoutée.
