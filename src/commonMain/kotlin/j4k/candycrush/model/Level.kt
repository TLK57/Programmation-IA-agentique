package j4k.candycrush.model

/** Objectif de collecte d'un type de bonbon. */
data class TileObjective(val tile: Tile, val goal: Int)

/** Niveau en mémoire, avec grille de départ, réserve et paramètres par défaut du jeu. */
class Level(
    levelData: String,
    reserveData: String? = null,
    val initialMoves: Int = DEFAULT_MOVES,
    val objectives: List<TileObjective> = DEFAULT_OBJECTIVES
) {
    /** Grille mutable de la partie. */
    val field: GameField = GameField.fromString(levelData)

    /** Réserve mutable, ou null si le niveau n'en définit pas. */
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }

    private val startingField = field.clone()
    private val startingReserve = reserve?.clone()

    init {
        require(initialMoves >= 0) { "Le nombre de coups ne peut pas être négatif." }
        require(objectives.all { it.goal >= 0 && it.tile.isTile() }) { "Objectif invalide." }
    }

    /** Fournit le prochain bonbon de la colonne et met à jour la réserve. */
    fun getNextTile(column: Int): Tile {
        require(column in 0 until field.columnsSize) { "Colonne hors grille : $column" }
        val currentReserve = reserve ?: return Tile.randomTile()
        require(column < currentReserve.columnsSize) { "Colonne absente de la réserve : $column" }
        for (row in currentReserve.rowSize - 1 downTo 0) {
            val tile = currentReserve[column, row]
            if (tile.isTile()) {
                currentReserve[column, row] = Tile.Hole
                for (targetRow in row downTo 1) {
                    if (currentReserve[column, targetRow].isHole()) {
                        var sourceRow = targetRow - 1
                        while (sourceRow >= 0 && !currentReserve[column, sourceRow].isTile()) sourceRow--
                        if (sourceRow >= 0) {
                            currentReserve[column, targetRow] = currentReserve[column, sourceRow]
                            currentReserve[column, sourceRow] = Tile.Hole
                        }
                    }
                }
                return tile
            }
        }
        return Tile.randomTile()
    }

    /** Restaure les grilles initiales pour recommencer le niveau. */
    internal fun reset() {
        copyField(startingField, field)
        if (reserve != null && startingReserve != null) copyField(startingReserve, reserve)
    }

    private fun copyField(source: GameField, target: GameField) {
        for (row in 0 until target.rowSize) {
            for (column in 0 until target.columnsSize) target[column, row] = source[column, row]
        }
    }

    companion object {
        /** Nombre initial de coups prévu par le cahier des charges. */
        const val DEFAULT_MOVES = 42

        /** Objectifs initiaux du niveau officiel. */
        val DEFAULT_OBJECTIVES = listOf(TileObjective(Tile.A, 18), TileObjective(Tile.C, 22))

        /** Crée le premier niveau avec sa configuration historique. */
        fun firstLevel() = Level(
            """
                [D,B,A,B,D]
                [B,E,C,A,B]
                [B,E,C,C,B]
                [C,C,E,C,D]
                [B,B,C,A,D]
                [A,C,B,E,E]
                [D,E,E,B,A]
                [E,D,A,E,C]
                [E,A,D,C,B]
            """.trimIndent(),
            """
                [E,C,B,A,D]
                [D,A,E,C,B]
            """.trimIndent()
        )

        /** Crée le second niveau, plus large et avec deux objectifs de collecte. */
        fun secondLevel() = Level(
            """
                [C,B,D,A,A,E]
                [A,C,E,A,E,B]
                [A,A,D,D,A,B]
                [E,D,A,E,A,E]
                [A,E,E,D,B,A]
                [E,B,C,D,B,E]
                [A,E,C,E,A,E]
                [E,B,A,E,A,A]
            """.trimIndent(),
            """
                [E,B,D,E,D,C]
                [D,E,D,C,C,B]
            """.trimIndent(),
            initialMoves = 30,
            objectives = listOf(TileObjective(Tile.B, 15), TileObjective(Tile.E, 15))
        )
    }
}
