package j4k.candycrush.model

/** Une ligne de cases de la grille. */
class Row {
    private val cells: MutableList<Tile>

    /** Crée une ligne initialisée avec des trous. */
    constructor(rowSize: Int) { cells = MutableList(rowSize) { Tile.Hole } }

    /** Crée une ligne à partir des cases indiquées. */
    constructor(vararg tiles: Tile) { cells = tiles.toMutableList() }

    /** Lit une case, ou renvoie [Tile.OutOfSpace] hors de la ligne. */
    operator fun get(column: Int): Tile = cells.getOrElse(column) { Tile.OutOfSpace }

    /** Modifie une case si la colonne existe. */
    operator fun set(column: Int, tile: Tile) { if (column in cells.indices) cells[column] = tile }

    /** Modifie une case à partir de son nom court. */
    operator fun set(column: Int, tileShortName: String) = set(column, Tile.getTile(tileShortName))

    /** Renvoie le nombre de cases. */
    fun size(): Int = cells.size

    override fun equals(other: Any?): Boolean = other is Row && cells == other.cells
    override fun hashCode(): Int = cells.hashCode()
    override fun toString(): String = cells.joinToString(prefix = "[", postfix = "]", separator = ", ") { it.shortName() }

    companion object {
        /** Crée la ligne sentinelle utilisée pour les accès hors grille. */
        fun outOfSpace(): Row = Row(0)
    }
}
