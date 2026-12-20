package j4k.candycrush.model

/**
 * Représente un niveau de jeu avec sa grille de départ, sa réserve optionnelle,
 * son nombre de coups autorisés et ses objectifs de collecte.
 */
class Level(
    levelData: String,
    reserveData: String? = null,
    val maxMoves: Int = DEFAULT_MAX_MOVES,
    val objectives: List<TileObjective> = DEFAULT_OBJECTIVES,
    private val randomTileProvider: () -> Tile = { Tile.randomTile() }
) {
    /**
     * Grille de jeu initialisée depuis `levelData`.
     */
    val field: GameField = GameField.fromString(levelData)

    /**
     * Réserve de bonbons alimentant le remplissage colonne par colonne, ou `null` si absente.
     */
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }

    private val initialField: GameField = field.clone()
    private val initialReserve: GameField? = reserve?.clone()

    /**
     * Restaure la grille et la réserve à leur état d'origine.
     */
    fun reset() {
        copyField(from = initialField, to = field)
        if (reserve != null && initialReserve != null) {
            copyField(from = initialReserve, to = reserve)
        }
    }

    private fun copyField(from: GameField, to: GameField) {
        for (row in 0 until from.rowSize) {
            for (column in 0 until from.columnsSize) {
                to[column, row] = from[column, row]
            }
        }
    }

    /**
     * Objectif de collecte d'un nombre [goal] de bonbons de type [tile].
     */
    data class TileObjective(val tile: Tile, val goal: Int)

    /**
     * Renvoie le prochain bonbon pour la colonne [column] en le retirant du bas de la réserve
     * (et en faisant descendre les bonbons restants), ou tire un bonbon au hasard si la colonne
     * de réserve est vide ou absente.
     */
    fun getNextTile(column: Int): Tile {
        val currentReserve = reserve
        if (currentReserve != null && column in 0 until currentReserve.columnsSize) {
            val candyRow = (currentReserve.rowSize - 1 downTo 0).firstOrNull { row ->
                currentReserve[column, row].isTile()
            }
            if (candyRow != null) {
                val nextTile = currentReserve[column, candyRow]
                for (row in candyRow downTo 1) {
                    currentReserve[column, row] = currentReserve[column, row - 1]
                }
                currentReserve[column, 0] = Tile.Hole
                return nextTile
            }
        }
        return randomTileProvider()
    }

    companion object {
        /** Nombre de coups par défaut du niveau officiel (section 4.6). */
        const val DEFAULT_MAX_MOVES = 42

        /** Objectifs par défaut du niveau officiel (section 4.6). */
        val DEFAULT_OBJECTIVES = listOf(
            TileObjective(Tile.A, 18),
            TileObjective(Tile.C, 22)
        )

        /** Grille de départ officielle de 5 colonnes × 9 lignes (section 4.6). */
        val DEFAULT_LEVEL_DATA = """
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

        /** Réserve officielle de 5 colonnes × 2 lignes (section 4.6). */
        val DEFAULT_RESERVE_DATA = """
            [E,C,B,A,D]
            [D,A,E,C,B]
        """.trimIndent()

        /**
         * Crée une nouvelle instance du niveau officiel décrit en section 4.6.
         */
        fun defaultLevel(randomTileProvider: () -> Tile = { Tile.randomTile() }): Level =
            Level(
                levelData = DEFAULT_LEVEL_DATA,
                reserveData = DEFAULT_RESERVE_DATA,
                maxMoves = DEFAULT_MAX_MOVES,
                objectives = DEFAULT_OBJECTIVES,
                randomTileProvider = randomTileProvider
            )
    }
}
