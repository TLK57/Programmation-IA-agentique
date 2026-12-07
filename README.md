# Candy Crush Clone

## Lancer le jeu et les tests

Avec un JDK 17 disponible (`JAVA_HOME` configuré), lancer le jeu avec `./gradlew runJvm` et les tests avec `./gradlew jvmTest` (Windows : `gradlew.bat`). KorGE 3.4.0, Kotlin et le wrapper Gradle fourni restent inchangés.

## Organisation

- `j4k.candycrush.model` contient `Tile`, `Row`, `GameField` et `Level`, indépendants de l'affichage.
- `j4k.candycrush.math.PositionGrid` convertit les coordonnées grille/pixels.
- `GameMechanics` implémente les échanges, détections, chutes et insertions.
- `GameProgress` porte le score, les objectifs, les coups et la décision victoire/défaite.
- `Main.kt` assemble la scène KorGE et les ressources visuelles ; `GameLogicTest` teste les règles sans fenêtre.

## Choix et écarts

Le niveau utilise les données du cahier des charges, avec les objectifs A=18 et C=22 et 42 coups. Les remplissages sont bas de colonne en premier ; le hasard utilise le tirage uniforme standard de Kotlin. Le rendu utilise la planche de bonbons et le fond fournis. Faute d'une API audio vérifiée dans l'environnement, sons et musique ne sont pas encore reliés à des contrôles audio ; l'interface et les règles visuelles essentielles sont présentes, mais certaines animations et le glisser tactile restent simplifiés en sélection de deux cases. Aucun module externe n'a été ajouté.
