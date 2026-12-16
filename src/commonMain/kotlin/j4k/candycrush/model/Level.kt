package j4k.candycrush.model

/**
 * Un niveau : la grille de départ, la réserve qui alimente le remplissage, le nombre de coups et les objectifs.
 * Les valeurs par défaut sont celles du niveau du jeu (section 4.6 du cahier des charges).
 *
 * @param levelData grille de départ en notation texte.
 * @param reserveData réserve en notation texte, ou `null` s'il n'y a pas de réserve.
 * @param maxMoves nombre de coups disponibles.
 * @param objectives bonbons à collecter.
 * @param randomTileSource source des bonbons tirés quand la réserve d'une colonne est vide (remplaçable dans les tests).
 */
class Level(
    private val levelData: String,
    private val reserveData: String? = null,
    val maxMoves: Int = DEFAULT_MAX_MOVES,
    val objectives: List<TileObjective> = DEFAULT_OBJECTIVES,
    private val randomTileSource: () -> Tile = { Tile.randomTile() },
) {

    /** La grille de jeu, lue depuis la notation texte. */
    val field: GameField = GameField.fromString(levelData)

    /** La réserve actuelle (son `toString()` donne la notation texte), ou `null` s'il n'y en a pas. */
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }

    /** Objectif de collecte : ramasser [goal] bonbons du type [tile]. */
    data class TileObjective(val tile: Tile, val goal: Int)

    /**
     * Prochain bonbon de la colonne [column] (EF-23) : le bonbon le plus bas de cette colonne de la réserve,
     * qui en est retiré pendant que les bonbons restants descendent d'une case. Quand la colonne de réserve
     * est vide (ou absente), le bonbon est tiré au hasard.
     */
    fun getNextTile(column: Int): Tile {
        val reserveField = reserve ?: return randomTileSource()
        val lowestRow = (reserveField.rowSize - 1 downTo 0).firstOrNull { reserveField[column, it].isTile() }
            ?: return randomTileSource()
        val tile = reserveField[column, lowestRow]
        shiftDown(reserveField, column, lowestRow)
        return tile
    }

    /** Remet la grille et la réserve dans leur état de départ (EF-31). Les objets [field] et [reserve] sont conservés. */
    fun restoreStart() {
        field.copyFrom(GameField.fromString(levelData))
        reserveData?.let { reserve?.copyFrom(GameField.fromString(it)) }
    }

    /** Tire un bonbon au hasard avec la source du niveau. */
    fun randomTile(): Tile = randomTileSource()

    /** Fait descendre d'une case les cases de la colonne situées au-dessus de [removedRow], et met un trou en haut. */
    private fun shiftDown(reserveField: GameField, column: Int, removedRow: Int) {
        for (row in removedRow downTo 1) {
            reserveField[column, row] = reserveField[column, row - 1]
        }
        reserveField[column, 0] = Tile.Hole
    }

    companion object {
        /** Nombre de coups du niveau du jeu. */
        const val DEFAULT_MAX_MOVES = 42

        private const val GOAL_A = 18
        private const val GOAL_C = 22

        /** Objectifs du niveau du jeu : 18 bonbons A et 22 bonbons C. */
        val DEFAULT_OBJECTIVES: List<TileObjective> = listOf(
            TileObjective(Tile.A, GOAL_A),
            TileObjective(Tile.C, GOAL_C),
        )

        /** Grille de départ du niveau du jeu (5 colonnes × 9 lignes, ligne 0 en haut). */
        val START_FIELD: String = """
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

        /** Réserve du niveau du jeu (5 colonnes × 2 lignes ; le bonbon le plus bas de chaque colonne sort en premier). */
        val START_RESERVE: String = """
            [E,C,B,A,D]
            [D,A,E,C,B]
        """.trimIndent()

        /** Crée le niveau du jeu, tel que décrit dans la section 4.6 du cahier des charges. */
        fun createDefault(): Level = Level(START_FIELD, START_RESERVE)
    }
}
