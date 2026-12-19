package j4k.candycrush.model

/**
 * Représente une ligne horizontale d'une grille de bonbons.
 */
class Row {
    private val tiles: Array<Tile>
    private val isOutOfSpace: Boolean

    /** Crée une ligne de [rowSize] cases initialisées à [Tile.Hole]. */
    constructor(rowSize: Int) {
        require(rowSize >= 0) { "La taille d'une ligne ne peut pas être négative : $rowSize" }
        this.tiles = Array(rowSize) { Tile.Hole }
        this.isOutOfSpace = false
    }

    /** Crée une ligne contenant les cases [tiles] dans l'ordre fourni. */
    constructor(vararg tiles: Tile) {
        this.tiles = Array(tiles.size) { index -> tiles[index] }
        this.isOutOfSpace = false
    }

    private constructor(isOutOfSpace: Boolean) {
        this.tiles = emptyArray()
        this.isOutOfSpace = isOutOfSpace
    }

    /** Retourne la case à l'indice [column], ou [Tile.OutOfSpace] si l'indice est hors ligne. */
    operator fun get(column: Int): Tile {
        if (isOutOfSpace || column !in tiles.indices) {
            return Tile.OutOfSpace
        }
        return tiles[column]
    }

    /** Modifie la case à l'indice [column] avec [tile] si l'indice est valide. */
    operator fun set(column: Int, tile: Tile) {
        if (!isOutOfSpace && column in tiles.indices) {
            tiles[column] = tile
        }
    }

    /** Modifie la case à l'indice [column] à partir de la lettre [tileShortName]. */
    operator fun set(column: Int, tileShortName: String) {
        set(column, Tile.getTile(tileShortName))
    }

    /** Retourne le nombre de cases de la ligne. */
    fun size(): Int = tiles.size

    /** Crée une copie indépendante de cette ligne. */
    fun copy(): Row {
        if (isOutOfSpace) return OUT_OF_SPACE_INSTANCE
        return Row(*tiles)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Row) return false
        return isOutOfSpace == other.isOutOfSpace && tiles.contentEquals(other.tiles)
    }

    override fun hashCode(): Int {
        var result = tiles.contentHashCode()
        result = 31 * result + isOutOfSpace.hashCode()
        return result
    }

    override fun toString(): String =
        tiles.joinToString(separator = ", ", prefix = "[", postfix = "]") { it.shortName() }

    companion object {
        private val OUT_OF_SPACE_INSTANCE = Row(isOutOfSpace = true)

        /** Retourne une ligne sentinelle représentant une ligne hors de la grille. */
        fun outOfSpace(): Row = OUT_OF_SPACE_INSTANCE
    }
}
