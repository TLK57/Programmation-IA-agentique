package j4k.candycrush.model

/**
 * Définit les données figées du deuxième niveau du jeu.
 */
object Level2 {
    const val COLUMNS = 6
    const val ROWS = 8
    const val MAX_MOVES = 30
    const val GOAL_B = 15
    const val GOAL_E = 15

    val LEVEL_DATA: String = """
        [C,B,D,A,A,E]
        [A,C,E,A,E,B]
        [A,A,D,D,A,B]
        [E,D,A,E,A,E]
        [A,E,E,D,B,A]
        [E,B,C,D,B,E]
        [A,E,C,E,A,E]
        [E,B,A,E,A,A]
    """.trimIndent()

    val RESERVE_DATA: String = """
        [E,B,D,E,D,C]
        [D,E,D,C,C,B]
    """.trimIndent()

    /** Retourne les objectifs du niveau 2 (collecter 15 B et 15 E). */
    fun objectives(): List<Level.TileObjective> = listOf(
        Level.TileObjective(Tile.B, GOAL_B),
        Level.TileObjective(Tile.E, GOAL_E)
    )

    /** Crée une nouvelle instance fraîche du niveau 2 avec sa grille et sa réserve d'origine. */
    fun create(randomTileProvider: () -> Tile = { Tile.randomTile() }): Level = Level(
        levelData = LEVEL_DATA,
        reserveData = RESERVE_DATA,
        maxMoves = MAX_MOVES,
        tileObjectives = objectives(),
        randomTileProvider = randomTileProvider
    )
}
