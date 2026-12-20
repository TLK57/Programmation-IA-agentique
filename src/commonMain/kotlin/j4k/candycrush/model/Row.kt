package j4k.candycrush.model

/**
 * Représente une ligne horizontale de la grille contenant des cases de type [Tile].
 */
class Row {
    private val tiles: Array<Tile>
    private val isOutOfSpace: Boolean

    private constructor(tiles: Array<Tile>, isOutOfSpace: Boolean) {
        this.tiles = tiles
        this.isOutOfSpace = isOutOfSpace
    }

    /**
     * Crée une ligne de [rowSize] cases initialisées à [Tile.Hole].
     */
    constructor(rowSize: Int) {
        require(rowSize >= 0) { "La taille d'une ligne doit être positive ou nulle : $rowSize" }
        this.tiles = Array(rowSize) { Tile.Hole }
        this.isOutOfSpace = false
    }

    /**
     * Crée une ligne contenant les cases [tiles] dans l'ordre indiqué.
     */
    constructor(vararg tiles: Tile) {
        this.tiles = Array(tiles.size) { index -> tiles[index] }
        this.isOutOfSpace = false
    }

    /**
     * Renvoie le contenu de la case à la colonne [column], ou [Tile.OutOfSpace] si hors de la ligne.
     */
    operator fun get(column: Int): Tile =
        if (isOutOfSpace || column !in tiles.indices) Tile.OutOfSpace else tiles[column]

    /**
     * Remplace le contenu de la case à la colonne [column] par [tile] si l'indice est valide.
     */
    operator fun set(column: Int, tile: Tile) {
        if (!isOutOfSpace && column in tiles.indices) {
            tiles[column] = tile
        }
    }

    /**
     * Remplace le contenu de la case à la colonne [column] par le type désigné par [tileShortName].
     */
    operator fun set(column: Int, tileShortName: String) {
        set(column, Tile.getTile(tileShortName))
    }

    /**
     * Renvoie le nombre de cases de la ligne.
     */
    fun size(): Int = tiles.size

    /**
     * Renvoie une copie indépendante de cette ligne.
     */
    internal fun copy(): Row =
        if (isOutOfSpace) this else Row(tiles.copyOf(), false)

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

    /**
     * Renvoie la représentation textuelle de la ligne, par exemple `[A, H, B]`.
     */
    override fun toString(): String =
        tiles.joinToString(prefix = "[", postfix = "]", separator = ", ") { it.shortName() }

    companion object {
        private val outOfSpaceRow = Row(emptyArray(), isOutOfSpace = true)

        /**
         * Renvoie la ligne sentinelle représentant une ligne située hors de la grille.
         */
        fun outOfSpace(): Row = outOfSpaceRow
    }
}
