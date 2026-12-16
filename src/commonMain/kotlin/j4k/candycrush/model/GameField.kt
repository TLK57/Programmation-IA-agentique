package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid.Position

/**
 * La grille de jeu : [columnsSize] colonnes et [rowSize] lignes, toutes les cases à [Tile.Hole] au départ.
 * Lire hors de la grille renvoie [Tile.OutOfSpace] ; écrire hors de la grille est sans effet.
 */
class GameField(val columnsSize: Int, val rowSize: Int) {

    private val rows: MutableList<Row> = MutableList(rowSize) { Row(columnsSize) }

    /** La case en ([column], [row]), ou [Tile.OutOfSpace] hors de la grille. */
    operator fun get(column: Int, row: Int): Tile = getRow(row)[column]

    /** La case à [position], ou [Tile.OutOfSpace] hors de la grille. */
    operator fun get(position: Position): Tile = get(position.column, position.row)

    /** La ligne [row] (modifiable), ou [Row.outOfSpace] hors de la grille. Attention : `field[ligne][colonne]`. */
    operator fun get(row: Int): Row = getRow(row)

    /** La ligne [row] (modifiable), ou [Row.outOfSpace] hors de la grille. */
    fun getRow(row: Int): Row = rows.getOrElse(row) { Row.outOfSpace() }

    /** Place [value] à [position] ; sans effet hors de la grille. */
    operator fun set(position: Position, value: Tile) {
        set(position.column, position.row, value)
    }

    /** Place [value] en ([column], [row]) ; sans effet hors de la grille. */
    operator fun set(column: Int, row: Int, value: Tile) {
        getRow(row)[column] = value
    }

    /** La colonne [column] de haut en bas ; lève [IllegalArgumentException] si elle est hors de la grille. */
    fun getColumn(column: Int): List<Tile> {
        require(column in 0 until columnsSize) { "Colonne hors de la grille : $column" }
        return rows.map { it[column] }
    }

    /** La case en ([column], [row]) avec sa position. */
    fun getTileCell(column: Int = 0, row: Int = 0): TileCell = TileCell(get(column, row), Position(column, row))

    /** La case à [position] avec sa position. */
    fun getTileCell(position: Position): TileCell = getTileCell(position.column, position.row)

    /** Copie indépendante de la grille : modifier la copie ne modifie pas l'original. */
    fun clone(): GameField {
        val copy = GameField(columnsSize, rowSize)
        rows.forEachIndexed { index, row -> copy.rows[index] = row.copy() }
        return copy
    }

    /**
     * Recopie dans cette grille le contenu de [other], qui doit avoir les mêmes dimensions.
     * Lève [IllegalArgumentException] sinon.
     */
    fun copyFrom(other: GameField) {
        require(other.columnsSize == columnsSize && other.rowSize == rowSize) { "Dimensions de grille différentes" }
        for (row in 0 until rowSize) {
            for (column in 0 until columnsSize) this[column, row] = other[column, row]
        }
    }

    /** Notation texte : une ligne par ligne de grille, séparées par `\n`, sans retour à la ligne final. */
    override fun toString(): String = rows.joinToString(separator = "\n")

    companion object {
        private const val ROW_START = '['
        private const val ROW_END = ']'
        private const val CELL_SEPARATOR = ','

        /**
         * Lit une grille en notation texte, par exemple `"[A, B]\n[H, C]"`.
         * Accepte les cases avec ou sans espaces, ignore l'indentation et les lignes vides.
         * Lève [IllegalArgumentException] si le texte est vide, mal formé ou si les lignes n'ont pas la même taille.
         */
        fun fromString(string: String): GameField {
            val parsedRows = string.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { parseRow(it) }
            require(parsedRows.isNotEmpty()) { "Grille vide" }
            val columns = parsedRows.first().size
            require(parsedRows.all { it.size == columns }) { "Les lignes de la grille n'ont pas toutes la même taille" }

            val field = GameField(columns, parsedRows.size)
            parsedRows.forEachIndexed { row, tiles ->
                tiles.forEachIndexed { column, tile -> field[column, row] = tile }
            }
            return field
        }

        private fun parseRow(line: String): List<Tile> {
            require(line.first() == ROW_START && line.last() == ROW_END) { "Ligne mal formée : $line" }
            val content = line.substring(1, line.length - 1).trim()
            if (content.isEmpty()) return emptyList()
            return content.split(CELL_SEPARATOR).map { Tile.getTile(it.trim()) }
        }
    }
}
