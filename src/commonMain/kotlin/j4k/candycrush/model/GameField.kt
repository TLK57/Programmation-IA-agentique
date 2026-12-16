package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid.Position

/**
 * La grille de jeu : [columnsSize] colonnes et [rowSize] lignes, toutes les cases à [Tile.Hole]
 * au départ. Colonne 0 à gauche, ligne 0 en haut ; toute lecture hors grille renvoie [Tile.OutOfSpace].
 */
class GameField(val columnsSize: Int, val rowSize: Int) {

    private val rows: MutableList<Row> = MutableList(rowSize) { Row(columnsSize) }

    /** Renvoie la case `(column, row)`, ou [Tile.OutOfSpace] hors grille. */
    operator fun get(column: Int, row: Int): Tile = getRow(row)[column]

    /** Renvoie la case à la [position] donnée, ou [Tile.OutOfSpace] hors grille. */
    operator fun get(position: Position): Tile = get(position.column, position.row)

    /** Renvoie la ligne [row] (modifiable), ou [Row.outOfSpace] hors grille. Attention : ligne d'abord. */
    operator fun get(row: Int): Row = getRow(row)

    /** Renvoie la ligne [row] (modifiable), ou [Row.outOfSpace] hors grille. */
    fun getRow(row: Int): Row = rows.getOrElse(row) { Row.outOfSpace() }

    /** Place [value] à la [position] donnée (sans effet hors grille). */
    operator fun set(position: Position, value: Tile) {
        set(position.column, position.row, value)
    }

    /** Place [value] dans la case `(column, row)` (sans effet hors grille). */
    operator fun set(column: Int, row: Int, value: Tile) {
        getRow(row)[column] = value
    }

    /**
     * Renvoie la colonne [column] de haut en bas.
     * Lève [IllegalArgumentException] si la colonne est hors de la grille.
     */
    fun getColumn(column: Int): List<Tile> {
        require(column in 0 until columnsSize) { "Colonne hors de la grille : $column" }
        return rows.map { it[column] }
    }

    /** Renvoie la case `(column, row)` avec sa position. */
    fun getTileCell(column: Int = 0, row: Int = 0): TileCell = TileCell(get(column, row), Position(column, row))

    /** Renvoie la case à la [position] donnée avec sa position. */
    fun getTileCell(position: Position): TileCell = getTileCell(position.column, position.row)

    /** Toutes les positions de la grille, ligne par ligne de haut en bas, de gauche à droite. */
    fun positions(): List<Position> =
        (0 until rowSize).flatMap { row -> (0 until columnsSize).map { column -> Position(column, row) } }

    /** Copie indépendante de la grille : modifier la copie ne modifie pas l'original. */
    fun clone(): GameField {
        val copy = GameField(columnsSize, rowSize)
        rows.forEachIndexed { index, row -> copy.rows[index] = row.copy() }
        return copy
    }

    override fun equals(other: Any?): Boolean =
        other is GameField && other.columnsSize == columnsSize && other.rows == rows

    override fun hashCode(): Int = rows.hashCode()

    /** Notation texte : une ligne par ligne de grille, séparées par `\n`, sans retour à la ligne final. */
    override fun toString(): String = rows.joinToString("\n")

    companion object {
        /**
         * Lit une grille en notation texte (`[A, B]` ou `[A,B]`, une ligne de grille par ligne de texte).
         * L'indentation et les lignes vides sont ignorées.
         */
        fun fromString(string: String): GameField {
            val parsedRows = string.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { parseRow(it) }
            val columns = parsedRows.maxOfOrNull { it.size } ?: 0
            val field = GameField(columns, parsedRows.size)
            parsedRows.forEachIndexed { row, tiles ->
                tiles.forEachIndexed { column, tile -> field[column, row] = tile }
            }
            return field
        }

        private fun parseRow(line: String): List<Tile> =
            line.removePrefix("[").removeSuffix("]")
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { Tile.getTile(it) }
    }
}
