package j4k.candycrush.model

/**
 * Définit un niveau du jeu : sa grille initiale, sa réserve de bonbons, le nombre maximum de coups et ses objectifs.
 */
class Level(
    levelData: String = DEFAULT_LEVEL_DATA,
    reserveData: String? = DEFAULT_RESERVE_DATA,
    val maxMoves: Int = DEFAULT_MAX_MOVES,
    val tileObjectives: List<TileObjective> = DEFAULT_OBJECTIVES
) {
    /** Grille de jeu du niveau. */
    val field: GameField = GameField.fromString(levelData)

    /** Réserve optionnelle alimentant les colonnes du bas vers le haut avant le tirage aléatoire. */
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }

    /** Objectif de collecte d'un type de bonbon donné. */
    data class TileObjective(
        val tile: Tile,
        val goal: Int
    )

    /**
     * Extrait et renvoie le prochain bonbon de la colonne [column] depuis la réserve (du bas vers le haut),
     * ou tire un bonbon au hasard si la réserve de cette colonne est épuisée.
     */
    fun getNextTile(column: Int): Tile {
        val res = reserve
        if (res != null && column in 0 until res.columnsSize) {
            for (row in (res.rowSize - 1) downTo 0) {
                val candidate = res[column, row]
                if (candidate.isTile()) {
                    for (r in row downTo 1) {
                        res[column, r] = res[column, r - 1]
                    }
                    res[column, 0] = Tile.Hole
                    return candidate
                }
            }
        }
        return Tile.randomTile()
    }

    companion object {
        const val DEFAULT_MAX_MOVES = 42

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

        val DEFAULT_RESERVE_DATA = """
            [E,C,B,A,D]
            [D,A,E,C,B]
        """.trimIndent()

        val DEFAULT_OBJECTIVES = listOf(
            TileObjective(Tile.A, 18),
            TileObjective(Tile.C, 22)
        )

        /** Crée une nouvelle instance du niveau officiel défini à la section 4.6 du cahier des charges. */
        fun defaultLevel(): Level = Level(
            levelData = DEFAULT_LEVEL_DATA,
            reserveData = DEFAULT_RESERVE_DATA,
            maxMoves = DEFAULT_MAX_MOVES,
            tileObjectives = DEFAULT_OBJECTIVES
        )
    }
}
