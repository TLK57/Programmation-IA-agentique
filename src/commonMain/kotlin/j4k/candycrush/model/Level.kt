package j4k.candycrush.model

/** Objectif de collecte d'un type de bonbon. */
data class TileObjective(val tile: Tile, val goal: Int)

/** Données du niveau et réserve alimentant les cases vides. */
class Level(
    levelData: String,
    reserveData: String? = null,
    val moves: Int = 42,
    val objectives: List<TileObjective> = listOf(TileObjective(Tile.A, 18), TileObjective(Tile.C, 22))
) {
    val field: GameField = GameField.fromString(levelData)
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }

    /** Retire le prochain bonbon du bas de la colonne de réserve, ou en tire un au hasard. */
    fun getNextTile(column: Int): Tile {
        val source = reserve ?: return Tile.randomTile()
        require(column in 0 until source.columnsSize) { "Colonne hors réserve : $column" }
        for (row in source.rowSize - 1 downTo 0) {
            val tile = source[column, row]
            if (tile.isTile()) {
                for (movingRow in row downTo 1) source[column, movingRow] = source[column, movingRow - 1]
                source[column, 0] = Tile.Hole
                return tile
            }
        }
        return Tile.randomTile()
    }
}
