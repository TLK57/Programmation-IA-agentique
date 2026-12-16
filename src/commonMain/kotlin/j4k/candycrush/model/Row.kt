package j4k.candycrush.model

/** Représente une ligne modifiable de la grille, ou une sentinelle hors limites. */
class Row {
    private val tiles: MutableList<Tile>
    private val readOnly: Boolean

    /** Crée une ligne de la taille indiquée, remplie de trous. */
    constructor(rowSize: Int) {
        require(rowSize >= 0) { "La taille d'une ligne ne peut pas être négative." }
        tiles = MutableList(rowSize) { Tile.Hole }
        readOnly = false
    }

    /** Crée une ligne contenant les cases dans l'ordre indiqué. */
    constructor(vararg tiles: Tile) {
        this.tiles = tiles.toMutableList()
        readOnly = false
    }

    private constructor(tiles: List<Tile>, readOnly: Boolean) {
        this.tiles = tiles.toMutableList()
        this.readOnly = readOnly
    }

    /** Renvoie la case demandée, ou [Tile.OutOfSpace] hors de la ligne. */
    operator fun get(column: Int): Tile =
        tiles.getOrElse(column) { Tile.OutOfSpace }

    /** Modifie une case existante de la ligne. */
    operator fun set(column: Int, tile: Tile) {
        if (readOnly) return
        require(column in tiles.indices) { "Colonne hors de la ligne : $column" }
        tiles[column] = tile
    }

    /** Modifie une case existante à partir de son nom court. */
    operator fun set(column: Int, tileShortName: String) {
        set(column, Tile.getTile(tileShortName))
    }

    /** Renvoie le nombre de cases de la ligne. */
    fun size(): Int = tiles.size

    /** Compare le contenu de cette ligne à celui d'une autre. */
    override fun equals(other: Any?): Boolean =
        this === other || (other is Row && tiles == other.tiles)

    /** Renvoie le code de hachage du contenu de cette ligne. */
    override fun hashCode(): Int = tiles.hashCode()

    /** Renvoie la ligne en notation texte. */
    override fun toString(): String = tiles.joinToString(prefix = "[", postfix = "]") { it.shortName() }

    companion object {
        /** Renvoie une ligne sentinelle dont chaque lecture est hors de la grille. */
        fun outOfSpace(): Row = Row(emptyList(), readOnly = true)
    }
}
