# Candy Crush

Jeu match 3 en Kotlin avec KorGE 3.4.0, selon le cahier des charges fourni.

## Lancer

Avec JDK 17, lancer le jeu avec `./gradlew runJvm` et les tests avec `./gradlew jvmTest` (Windows : `gradlew.bat`).

## Organisation

- `j4k.candycrush.model` contient `Tile`, `Row`, `GameField` et `Level`, sans dépendance d'affichage.
- `j4k.candycrush.math.PositionGrid` convertit les coordonnées grille/écran.
- `j4k.candycrush.GameMechanics` gère les échanges, suites, chutes et remplissages.
- `j4k.candycrush.GameSession` gère score, objectifs et résolution des vagues.
- `j4k.candycrush.MainKt` construit la scène KorGE et reçoit les gestes.
- `src/commonTest/kotlin` couvre le modèle et des scénarios de jeu déterministes.

## Choix et écarts

Les bonbons sont représentés par des cercles colorés et leurs lettres afin de garder l'affichage simple. Le niveau et sa réserve reprennent les données du cahier. Le tirage du remplissage après épuisement de la réserve est uniforme parmi A à E. Aucune dépendance externe n'a été ajoutée.

Les animations restent limitées à un bref verrouillage après un coup ; les sons, la musique et le rendu avec les planches d'images fournies ne sont pas reliés. Les commandes de réglage sont affichées sous forme textuelle. Ces points ne reproduisent pas encore toutes les exigences visuelles et audio.
