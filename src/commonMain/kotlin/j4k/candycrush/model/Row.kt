package j4k.candycrush.model

/**
 * Représente une ligne horizontale de cases dans la grille.
 */
class Row private constructor(
    private val cells: MutableList<Tile>,
    private val isOutOfSpaceRow: Boolean
) {
    /** Crée une ligne de [rowSize] cases initialisées à [Tile.Hole]. */
    constructor(rowSize: Int) : this(MutableList(rowSize.coerceAtLeast(0)) { Tile.Hole }, false)

    /** Crée une ligne contenant exactement les [tiles] fournies dans l'ordre. */
    constructor(vararg tiles: Tile) : this(tiles.toMutableList(), false)

    /** Renvoie la case à l'indice [column], ou [Tile.OutOfSpace] si hors bornes. */
    operator fun get(column: Int): Tile {
        if (isOutOfSpaceRow || column !in cells.indices) return Tile.OutOfSpace
        return cells[column]
    }

    /** Modifie la case à l'indice [column] si l'indice est valide et que la ligne n'est pas hors grille. */
    operator fun set(column: Int, tile: Tile) {
        if (!isOutOfSpaceRow && column in cells.indices) {
            cells[column] = tile
        }
    }

    /** Modifie la case à l'indice [column] à partir de sa lettre courte [tileShortName]. */
    operator fun set(column: Int, tileShortName: String) {
        set(column, Tile.getTile(tileShortName))
    }

    /** Renvoie le nombre de colonnes de cette ligne. */
    fun size(): Int = cells.size

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Row) return false
        return isOutOfSpaceRow == other.isOutOfSpaceRow && cells == other.cells
    }

    override fun hashCode(): Int {
        var result = cells.hashCode()
        result = 31 * result + isOutOfSpaceRow.hashCode()
        return result
    }

    override fun toString(): String = cells.joinToString(prefix = "[", postfix = "]", separator = ", ") { it.shortName() }

    companion object {
        private val OUT_OF_SPACE_INSTANCE = Row(mutableListOf(), true)

        /** Renvoie la ligne sentinelle représentant une ligne hors de la grille. */
        fun outOfSpace(): Row = OUT_OF_SPACE_INSTANCE
    }
}
