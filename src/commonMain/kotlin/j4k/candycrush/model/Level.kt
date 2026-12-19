package j4k.candycrush.model

/**
 * Représente un niveau jouable avec sa grille de départ, sa réserve optionnelle,
 * son nombre maximal de coups et ses objectifs de collecte.
 */
class Level(
    levelData: String,
    reserveData: String? = null,
    val maxMoves: Int = DEFAULT_MAX_MOVES,
    val tileObjectives: List<TileObjective> = defaultObjectives(),
    private val randomTileProvider: () -> Tile = { Tile.randomTile() }
) {
    /** Grille de jeu du niveau, initialisée depuis [levelData]. */
    val field: GameField = GameField.fromString(levelData)

    /** Réserve de bonbons alimentant chaque colonne avant de passer au tirage aléatoire. */
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }

    /**
     * Objectif de collecte consistant à supprimer [goal] bonbons de type [tile].
     */
    data class TileObjective(
        val tile: Tile,
        val goal: Int
    )

    /**
     * Fournit le prochain bonbon pour la colonne [column].
     * Consomme d'abord le bonbon le plus bas de la colonne dans la réserve,
     * puis passe à un tirage aléatoire lorsque la colonne de réserve est vide.
     */
    fun getNextTile(column: Int): Tile {
        val currentReserve = reserve ?: return randomTileProvider()
        if (column !in 0 until currentReserve.columnsSize) {
            return randomTileProvider()
        }

        val lowestTileRow = (currentReserve.rowSize - 1 downTo 0)
            .firstOrNull { r -> currentReserve[column, r].isTile() }
            ?: return randomTileProvider()

        val nextTile = currentReserve[column, lowestTileRow]
        currentReserve[column, lowestTileRow] = Tile.Hole
        dropReserveColumn(currentReserve, column, lowestTileRow)
        return nextTile
    }

    private fun dropReserveColumn(reserveField: GameField, column: Int, emptiedRow: Int) {
        for (r in emptiedRow downTo 1) {
            reserveField[column, r] = reserveField[column, r - 1]
        }
        reserveField[column, 0] = Tile.Hole
    }

    companion object {
        const val DEFAULT_MAX_MOVES = 42
        const val DEFAULT_GOAL_A = 18
        const val DEFAULT_GOAL_C = 22

        /** Retourne les objectifs par défaut du niveau officiel (18 A et 22 C). */
        fun defaultObjectives(): List<TileObjective> = listOf(
            TileObjective(Tile.A, DEFAULT_GOAL_A),
            TileObjective(Tile.C, DEFAULT_GOAL_C)
        )
    }
}
