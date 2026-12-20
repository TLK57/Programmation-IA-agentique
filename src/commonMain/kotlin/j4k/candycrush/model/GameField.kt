package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/** Grille rectangulaire de cases. */
class GameField(val columnsSize: Int, val rowSize: Int) {
    private val rows = MutableList(rowSize) { Row(columnsSize) }

    /** Lit une case par colonne puis ligne. */
    operator fun get(column: Int, row: Int): Tile = getRow(row)[column]
    /** Lit une case par position. */
    operator fun get(position: PositionGrid.Position): Tile = get(position.column, position.row)
    /** Renvoie une ligne modifiable, ou la ligne sentinelle hors grille. */
    operator fun get(row: Int): Row = getRow(row)
    /** Renvoie une ligne modifiable, ou la ligne sentinelle hors grille. */
    fun getRow(row: Int): Row = rows.getOrElse(row) { Row.outOfSpace() }

    /** Modifie une case par position. */
    operator fun set(position: PositionGrid.Position, value: Tile) { set(position.column, position.row, value) }
    /** Modifie une case par colonne puis ligne. */
    operator fun set(column: Int, row: Int, value: Tile) { if (row in rows.indices) rows[row][column] = value }

    /** Renvoie une colonne de haut en bas. */
    fun getColumn(column: Int): List<Tile> {
        require(column in 0 until columnsSize) { "Colonne hors grille : $column" }
        return rows.map { it[column] }
    }

    /** Renvoie la case et sa position. */
    fun getTileCell(column: Int = 0, row: Int = 0): TileCell = TileCell(get(column, row), PositionGrid.Position(column, row))
    /** Renvoie la case et sa position. */
    fun getTileCell(position: PositionGrid.Position): TileCell = getTileCell(position.column, position.row)

    /** Crée une copie indépendante de la grille. */
    fun clone(): GameField = fromString(toString())
    override fun toString(): String = rows.joinToString("\n")

    companion object {
        /** Lit une grille en notation texte. */
        fun fromString(string: String): GameField {
            val parsed = string.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { line ->
                require(line.startsWith("[") && line.endsWith("]")) { "Ligne invalide : $line" }
                val body = line.substring(1, line.length - 1).trim()
                if (body.isEmpty()) emptyList() else body.split(',').map { Tile.getTile(it.trim()) }
            }
            require(parsed.isNotEmpty() && parsed.all { it.size == parsed.first().size }) { "Grille vide ou non rectangulaire" }
            val field = GameField(parsed.first().size, parsed.size)
            parsed.forEachIndexed { row, tiles -> tiles.forEachIndexed { column, tile -> field[column, row] = tile } }
            return field
        }
    }
}
