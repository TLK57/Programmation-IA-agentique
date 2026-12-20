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
    var score: Int = 0
        private set
    var movesRemaining: Int = moves
        private set
    private val collected = objectives.associate { it.tile to 0 }.toMutableMap()
    val objectiveRemaining: Map<Tile, Int> get() = objectives.associate { it.tile to (it.goal - (collected[it.tile] ?: 0)).coerceAtLeast(0) }
    var result: Result = Result.IN_PROGRESS
        private set

    enum class Result { IN_PROGRESS, WON, LOST }

    /** Enregistre une vague supprimée et ses points avec son multiplicateur. */
    fun recordWave(tiles: List<Tile>, multiplier: Int) {
        require(multiplier > 0)
        tiles.forEach { tile -> if (collected.containsKey(tile)) collected[tile] = (collected[tile] ?: 0) + 1 }
        score += tiles.size * POINTS_PER_TILE * multiplier
    }

    /** Enregistre un coup terminé et détermine l'issue après toutes ses vagues. */
    fun finishTurn() {
        if (result != Result.IN_PROGRESS) return
        movesRemaining = (movesRemaining - 1).coerceAtLeast(0)
        result = if (objectiveRemaining.values.all { it == 0 }) Result.WON
        else if (movesRemaining == 0) Result.LOST else Result.IN_PROGRESS
    }

    /** Réinitialise les compteurs de la partie. */
    fun resetProgress() {
        score = 0
        movesRemaining = moves
        objectives.forEach { collected[it.tile] = 0 }
        result = Result.IN_PROGRESS
    }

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

    companion object { const val POINTS_PER_TILE = 20 }
}
