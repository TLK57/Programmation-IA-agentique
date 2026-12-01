package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/**
 * Grille rectangulaire de [columnsSize] colonnes et [rowSize] lignes.
 * Colonne 0 à gauche, ligne 0 en haut.
 */
class GameField(
    val columnsSize: Int,
    val rowSize: Int
) {
    private val rows: MutableList<Row> = MutableList(rowSize.coerceAtLeast(0)) { Row(columnsSize) }

    /** Lit la case en ([column], [row]), ou [Tile.OutOfSpace] hors de la grille. */
    operator fun get(column: Int, row: Int): Tile {
        if (row !in rows.indices) return Tile.OutOfSpace
        return rows[row][column]
    }

    /** Lit la case à [position], ou [Tile.OutOfSpace] hors de la grille. */
    operator fun get(position: PositionGrid.Position): Tile = get(position.column, position.row)

    /** Renvoie la ligne modifiable d'indice [row], ou [Row.outOfSpace] hors de la grille. */
    operator fun get(row: Int): Row = getRow(row)

    /** Renvoie la ligne modifiable d'indice [row], ou [Row.outOfSpace] hors de la grille. */
    fun getRow(row: Int): Row {
        if (row !in rows.indices) return Row.outOfSpace()
        return rows[row]
    }

    /** Écrit [value] à [position] si la position est dans la grille. */
    operator fun set(position: PositionGrid.Position, value: Tile) {
        set(position.column, position.row, value)
    }

    /** Écrit [value] en ([column], [row]) si la position est dans la grille. */
    operator fun set(column: Int, row: Int, value: Tile) {
        if (row in rows.indices) {
            rows[row][column] = value
        }
    }

    /**
     * Renvoie les cases de la colonne [column] de haut en bas.
     * @throws IllegalArgumentException si [column] est hors de la grille.
     */
    fun getColumn(column: Int): List<Tile> {
        if (column !in 0 until columnsSize) {
            throw IllegalArgumentException("Column $column out of bounds for columnsSize=$columnsSize")
        }
        return (0 until rowSize).map { r -> rows[r][column] }
    }

    /** Renvoie le [TileCell] correspondant à ([column], [row]). */
    fun getTileCell(column: Int = 0, row: Int = 0): TileCell =
        TileCell(get(column, row), PositionGrid.Position(column, row))

    /** Renvoie le [TileCell] correspondant à [position]. */
    fun getTileCell(position: PositionGrid.Position): TileCell =
        getTileCell(position.column, position.row)

    /** Crée une copie profonde et indépendante de cette grille. */
    fun clone(): GameField {
        val copy = GameField(columnsSize, rowSize)
        for (r in 0 until rowSize) {
            for (c in 0 until columnsSize) {
                copy[c, r] = this[c, r]
            }
        }
        return copy
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameField) return false
        return columnsSize == other.columnsSize && rowSize == other.rowSize && rows == other.rows
    }

    override fun hashCode(): Int {
        var result = columnsSize
        result = 31 * result + rowSize
        result = 31 * result + rows.hashCode()
        return result
    }

    override fun toString(): String = rows.joinToString(separator = "\n") { it.toString() }

    companion object {
        /**
         * Construit un [GameField] à partir de sa notation texte (lignes `[A, B, H]`).
         */
        fun fromString(string: String): GameField {
            val lines = string.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (lines.isEmpty()) return GameField(0, 0)

            val parsedRows = lines.map { line ->
                val content = line.removePrefix("[").removeSuffix("]").trim()
                if (content.isEmpty()) {
                    emptyList()
                } else {
                    content.split(",").map { token -> Tile.getTile(token.trim()) }
                }
            }

            val rowCount = parsedRows.size
            val colCount = parsedRows.maxOfOrNull { it.size } ?: 0
            val field = GameField(colCount, rowCount)

            for (r in 0 until rowCount) {
                val rowTiles = parsedRows[r]
                for (c in rowTiles.indices) {
                    field[c, r] = rowTiles[c]
                }
            }
            return field
        }
    }
}
