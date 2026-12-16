package j4k.candycrush.model

/**
 * Une ligne de la grille. Toute lecture hors de la ligne renvoie [Tile.OutOfSpace] ;
 * toute écriture hors de la ligne est ignorée.
 */
class Row private constructor(private val tiles: MutableList<Tile>) {

    /** Crée une ligne de [rowSize] cases, toutes à [Tile.Hole]. */
    constructor(rowSize: Int) : this(MutableList(rowSize) { Tile.Hole })

    /** Crée une ligne contenant les cases [tiles], dans l'ordre. */
    constructor(vararg tiles: Tile) : this(tiles.toMutableList())

    /** Renvoie la case de la colonne [column], ou [Tile.OutOfSpace] hors de la ligne. */
    operator fun get(column: Int): Tile = tiles.getOrElse(column) { Tile.OutOfSpace }

    /** Place [tile] dans la colonne [column] (sans effet hors de la ligne). */
    operator fun set(column: Int, tile: Tile) {
        if (column in tiles.indices) tiles[column] = tile
    }

    /** Place la case de lettre [tileShortName] (par exemple `"E"`) dans la colonne [column]. */
    operator fun set(column: Int, tileShortName: String) {
        set(column, Tile.getTile(tileShortName))
    }

    /** Nombre de cases de la ligne. */
    fun size(): Int = tiles.size

    /** Copie indépendante de la ligne. */
    internal fun copy(): Row = Row(tiles.toMutableList())

    override fun equals(other: Any?): Boolean = other is Row && other.tiles == tiles

    override fun hashCode(): Int = tiles.hashCode()

    /** Notation texte, par exemple `[A, H, B]`. */
    override fun toString(): String = tiles.joinToString(", ", "[", "]") { it.shortName() }

    companion object {
        /** Ligne renvoyée pour une ligne hors de la grille : toute lecture y renvoie [Tile.OutOfSpace]. */
        fun outOfSpace(): Row = Row(0)
    }
}
