package j4k.candycrush.model

/** Ligne mutable de cases d'une grille. */
class Row {
    private val tiles: MutableList<Tile>

    /** Crée une ligne vide de la taille demandée. */
    constructor(rowSize: Int) {
        require(rowSize >= 0) { "La taille d'une ligne ne peut pas être négative." }
        tiles = MutableList(rowSize) { Tile.Hole }
    }

    /** Crée une ligne avec les cases fournies dans leur ordre. */
    constructor(vararg tiles: Tile) {
        this.tiles = tiles.toMutableList()
    }

    /** Lit une case, ou renvoie [Tile.OutOfSpace] hors de la ligne. */
    operator fun get(column: Int): Tile = tiles.getOrElse(column) { Tile.OutOfSpace }

    /** Modifie une case si sa colonne appartient à la ligne. */
    operator fun set(column: Int, tile: Tile) {
        if (column in tiles.indices) tiles[column] = tile
    }

    /** Modifie une case à partir de sa lettre de notation. */
    operator fun set(column: Int, tileShortName: String) {
        set(column, Tile.getTile(tileShortName))
    }

    /** Renvoie le nombre de cases de la ligne. */
    fun size(): Int = tiles.size

    /** Compare cette ligne au contenu d'une autre ligne. */
    override fun equals(other: Any?): Boolean = other is Row && tiles == other.tiles

    /** Renvoie un hash cohérent avec l'égalité par contenu. */
    override fun hashCode(): Int = tiles.hashCode()

    /** Renvoie la notation texte des cases de cette ligne. */
    override fun toString(): String = tiles.joinToString(prefix = "[", postfix = "]", separator = ", ") {
        it.shortName()
    }

    companion object {
        /** Crée la ligne sentinelle utilisée pour les accès hors grille. */
        fun outOfSpace(): Row = Row(0)
    }
}
