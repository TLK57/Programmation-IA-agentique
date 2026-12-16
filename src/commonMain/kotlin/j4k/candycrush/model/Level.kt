package j4k.candycrush.model

/**
 * Décrit une grille, sa réserve et les objectifs d'un niveau.
 *
 * @param levelData grille initiale en notation texte
 * @param reserveData réserve facultative en notation texte
 * @param maxMoves nombre maximal de coups
 * @param tileObjectives objectifs de collecte
 */
class Level(
    levelData: String,
    reserveData: String? = null,
    val maxMoves: Int = DEFAULT_MAX_MOVES,
    val tileObjectives: List<TileObjective> = DEFAULT_TILE_OBJECTIVES
) {
    /** Grille principale du niveau. */
    val field: GameField = GameField.fromString(levelData)

    /** Réserve de bonbons, ou null si le niveau n'en définit pas. */
    val reserve: GameField? = reserveData?.let(GameField::fromString)
    private val initialField = field.clone()
    private val initialReserve = reserve?.clone()

    init {
        require(maxMoves >= 0) { "Le nombre de coups ne peut pas être négatif." }
        require(tileObjectives.all { it.goal >= 0 }) { "Un objectif ne peut pas être négatif." }
    }

    /** Renvoie le prochain bonbon de la colonne et met à jour la réserve. */
    fun getNextTile(column: Int): Tile {
        require(column in 0 until field.columnsSize) { "Colonne hors de la grille : $column" }
        val tileReserve = reserve ?: return Tile.randomTile()
        require(column < tileReserve.columnsSize) { "Colonne absente de la réserve : $column" }

        for (row in tileReserve.rowSize - 1 downTo 0) {
            val tile = tileReserve[column, row]
            if (!tile.isTile()) continue

            for (aboveRow in row downTo 1) {
                tileReserve[column, aboveRow] = tileReserve[column, aboveRow - 1]
            }
            tileReserve[column, 0] = Tile.Hole
            return tile
        }
        return Tile.randomTile()
    }

    /** Restaure la grille et la réserve à leur état initial. */
    fun restoreInitialState() {
        copyField(initialField, field)
        if (reserve != null && initialReserve != null) {
            copyField(initialReserve, reserve)
        }
    }

    private fun copyField(source: GameField, target: GameField) {
        for (row in 0 until source.rowSize) {
            for (column in 0 until source.columnsSize) {
                target[column, row] = source[column, row]
            }
        }
    }

    /** Objectif de collecte pour un type de bonbon. */
    /** Objectif de collecte d'un type de bonbon. */
    data class TileObjective(val tile: Tile, val goal: Int)

    companion object {
        /** Crée le niveau fourni dans le cahier des charges. */
        fun defaultLevel(): Level = Level(DEFAULT_LEVEL_DATA, DEFAULT_RESERVE_DATA)

        /** Grille initiale du niveau de référence. */
        const val DEFAULT_LEVEL_DATA = """[D,B,A,B,D]
[B,E,C,A,B]
[B,E,C,C,B]
[C,C,E,C,D]
[B,B,C,A,D]
[A,C,B,E,E]
[D,E,E,B,A]
[E,D,A,E,C]
[E,A,D,C,B]"""

        /** Réserve initiale du niveau de référence. */
        const val DEFAULT_RESERVE_DATA = """[E,C,B,A,D]
[D,A,E,C,B]"""

        const val DEFAULT_MAX_MOVES = 42
        val DEFAULT_TILE_OBJECTIVES = listOf(
            TileObjective(Tile.A, 18),
            TileObjective(Tile.C, 22)
        )
    }
}
