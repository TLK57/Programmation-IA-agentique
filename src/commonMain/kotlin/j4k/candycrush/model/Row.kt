package j4k.candycrush.model

/**
 * Une ligne de la grille. Lire une colonne qui n'existe pas renvoie [Tile.OutOfSpace] ;
 * écrire dans une colonne qui n'existe pas est sans effet.
 */
class Row private constructor(private val tiles: MutableList<Tile>) {

    /** Crée une ligne de [rowSize] cases, toutes à [Tile.Hole]. */
    constructor(rowSize: Int) : this(MutableList(rowSize) { Tile.Hole })

    /** Crée une ligne contenant ces cases, dans l'ordre. */
    constructor(vararg tiles: Tile) : this(tiles.toMutableList())

    /** La case de la colonne [column], ou [Tile.OutOfSpace] si la colonne est hors de la ligne. */
    operator fun get(column: Int): Tile = tiles.getOrElse(column) { Tile.OutOfSpace }

    /** Place [tile] dans la colonne [column] ; sans effet si la colonne est hors de la ligne. */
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

    /** Notation texte de la ligne, par exemple `[A, H, B]`. */
    override fun toString(): String = tiles.joinToString(separator = ", ", prefix = "[", postfix = "]") { it.shortName() }

    companion object {
        /** Ligne renvoyée pour une ligne hors de la grille : toute lecture y renvoie [Tile.OutOfSpace]. */
        fun outOfSpace(): Row = Row(0)
    }
}
