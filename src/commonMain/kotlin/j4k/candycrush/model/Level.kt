package j4k.candycrush.model

/**
 * Un niveau : la grille de départ ([levelData], notation texte), la réserve facultative
 * ([reserveData]), le nombre de coups ([maxMoves]) et les objectifs de collecte ([objectives]).
 * [tileSupplier] fournit les bonbons quand une colonne de la réserve est vide (hasard par défaut,
 * remplaçable par une source déterministe pour les tests).
 */
class Level(
    levelData: String,
    reserveData: String? = null,
    val maxMoves: Int = DefaultLevel.MAX_MOVES,
    val objectives: List<TileObjective> = DefaultLevel.OBJECTIVES,
    private val tileSupplier: () -> Tile = { Tile.randomTile() },
) {

    /** Objectif de collecte : supprimer au moins [goal] bonbons de type [tile]. */
    data class TileObjective(val tile: Tile, val goal: Int)

    /** La grille de jeu, lue depuis `levelData`. */
    val field: GameField = GameField.fromString(levelData)

    /** La réserve actuelle (ou `null` s'il n'y en a pas) ; son `toString()` donne la notation texte. */
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }

    /**
     * Renvoie le prochain bonbon de la colonne [column] (règle EF-23) : le bonbon le plus bas de la
     * colonne de réserve, qui en est retiré (les bonbons restants descendent d'une case) ;
     * quand la colonne de réserve est vide, un bonbon de [tileSupplier].
     */
    fun getNextTile(column: Int): Tile = takeFromReserve(column) ?: tileSupplier()

    private fun takeFromReserve(column: Int): Tile? {
        val store = reserve ?: return null
        if (column !in 0 until store.columnsSize) return null
        val tiles = store.getColumn(column).filter { it.isTile() }
        if (tiles.isEmpty()) return null
        val remaining = tiles.dropLast(1)
        val firstTileRow = store.rowSize - remaining.size
        for (row in 0 until store.rowSize) {
            store[column, row] = if (row < firstTileRow) Tile.Hole else remaining[row - firstTileRow]
        }
        return tiles.last()
    }
}

/** Alias pratique : `TileObjective` désigne aussi [Level.TileObjective]. */
typealias TileObjective = Level.TileObjective

/** Les données du niveau unique du jeu (section 4.6 du cahier des charges). */
object DefaultLevel {
    /** Grille de départ, 5 colonnes × 9 lignes. */
    val GRID: String = """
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

    /** Réserve, 5 colonnes × 2 lignes (le bonbon le plus bas de chaque colonne sort en premier). */
    val RESERVE: String = """
        [E,C,B,A,D]
        [D,A,E,C,B]
    """.trimIndent()

    /** Nombre de coups disponibles. */
    const val MAX_MOVES: Int = 42

    /** Nombre de bonbons A à collecter. */
    const val GOAL_A: Int = 18

    /** Nombre de bonbons C à collecter. */
    const val GOAL_C: Int = 22

    /** Objectifs du niveau : 18 bonbons A et 22 bonbons C. */
    val OBJECTIVES: List<Level.TileObjective> = listOf(
        Level.TileObjective(Tile.A, GOAL_A),
        Level.TileObjective(Tile.C, GOAL_C),
    )

    /** Crée le niveau d'origine, avec une source de bonbons au hasard remplaçable. */
    fun create(tileSupplier: () -> Tile = { Tile.randomTile() }): Level =
        Level(GRID, RESERVE, MAX_MOVES, OBJECTIVES, tileSupplier)
}

/** Les données du niveau 2. */
object SecondLevel {
    /** Grille de départ, 6 colonnes × 8 lignes. */
    val GRID: String = """
        [C,B,D,A,A,E]
        [A,C,E,A,E,B]
        [A,A,D,D,A,B]
        [E,D,A,E,A,E]
        [A,E,E,D,B,A]
        [E,B,C,D,B,E]
        [A,E,C,E,A,E]
        [E,B,A,E,A,A]
    """.trimIndent()

    /** Réserve, 6 colonnes × 2 lignes (le bonbon le plus bas de chaque colonne sort en premier). */
    val RESERVE: String = """
        [E,B,D,E,D,C]
        [D,E,D,C,C,B]
    """.trimIndent()

    /** Nombre de coups disponibles. */
    const val MAX_MOVES: Int = 30

    /** Nombre de bonbons B à collecter. */
    const val GOAL_B: Int = 15

    /** Nombre de bonbons E à collecter. */
    const val GOAL_E: Int = 15

    /** Objectifs du niveau : 15 bonbons B et 15 bonbons E. */
    val OBJECTIVES: List<Level.TileObjective> = listOf(
        Level.TileObjective(Tile.B, GOAL_B),
        Level.TileObjective(Tile.E, GOAL_E),
    )

    /** Crée le niveau 2, avec une source de bonbons au hasard remplaçable. */
    fun create(tileSupplier: () -> Tile = { Tile.randomTile() }): Level =
        Level(GRID, RESERVE, MAX_MOVES, OBJECTIVES, tileSupplier)
}

/** La suite des niveaux du jeu, dans l'ordre où le joueur les enchaîne. */
object Levels {
    /** Une fabrique par niveau (niveau 1, puis niveau 2), toutes branchées sur la même source [tileSupplier]. */
    fun factories(tileSupplier: () -> Tile = { Tile.randomTile() }): List<() -> Level> = listOf(
        { DefaultLevel.create(tileSupplier) },
        { SecondLevel.create(tileSupplier) },
    )
}
