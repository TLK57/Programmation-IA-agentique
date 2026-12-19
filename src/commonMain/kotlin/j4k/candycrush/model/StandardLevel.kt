package j4k.candycrush.model

/**
 * Définit les données figées du niveau officiel décrit dans la section 4.6 du cahier des charges.
 */
object StandardLevel {
    const val COLUMNS = 5
    const val ROWS = 9
    const val MAX_MOVES = Level.DEFAULT_MAX_MOVES

    val LEVEL_DATA: String = """
        [D,B,A,B,D]
        [B,E,C,A,B]
        [B,E,C,C,B]
        [C,C,E,C,D]
        [B,B,C,A,D]
        [A,C,B,E,E]
        [D,E,E,B,A]
        [E,D,A,E,C]
        [E,A,D,C,B]
    """.trimIndent()

    val RESERVE_DATA: String = """
        [E,C,B,A,D]
        [D,A,E,C,B]
    """.trimIndent()

    /** Crée une nouvelle instance fraîche du niveau officiel avec sa grille et sa réserve d'origine. */
    fun create(randomTileProvider: () -> Tile = { Tile.randomTile() }): Level = Level(
        levelData = LEVEL_DATA,
        reserveData = RESERVE_DATA,
        maxMoves = MAX_MOVES,
        tileObjectives = Level.defaultObjectives(),
        randomTileProvider = randomTileProvider
    )
}
