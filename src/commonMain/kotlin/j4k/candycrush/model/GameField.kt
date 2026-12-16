package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/** Grille rectangulaire mutable dont les lignes et colonnes commencent à zéro. */
class GameField(val columnsSize: Int, val rowSize: Int) {
    private val rows: List<Row>

    init {
        require(columnsSize >= 0 && rowSize >= 0) { "Les dimensions de la grille doivent être positives ou nulles." }
        rows = List(rowSize) { Row(columnsSize) }
    }

    /** Lit le contenu d'une case, en renvoyant [Tile.OutOfSpace] hors grille. */
    operator fun get(column: Int, row: Int): Tile = getRow(row)[column]

    /** Lit le contenu de la case indiquée. */
    operator fun get(position: PositionGrid.Position): Tile = get(position.column, position.row)

    /** Renvoie une ligne modifiable, ou une ligne sentinelle hors grille. */
    operator fun get(row: Int): Row = getRow(row)

    /** Renvoie une ligne modifiable, ou une ligne sentinelle hors grille. */
    fun getRow(row: Int): Row = rows.getOrElse(row) { Row.outOfSpace() }

    /** Modifie la case indiquée par sa position. */
    operator fun set(position: PositionGrid.Position, value: Tile) {
        set(position.column, position.row, value)
    }

    /** Modifie la case indiquée par colonne puis ligne. */
    operator fun set(column: Int, row: Int, value: Tile) {
        if (row in rows.indices) rows[row][column] = value
    }

    /** Renvoie une colonne de haut en bas ou lève une exception si elle n'existe pas. */
    fun getColumn(column: Int): List<Tile> {
        require(column in 0 until columnsSize) { "Colonne hors grille : $column" }
        return rows.map { it[column] }
    }

    /** Renvoie la case et sa position. */
    fun getTileCell(column: Int = 0, row: Int = 0): TileCell =
        TileCell(get(column, row), PositionGrid.Position(column, row))

    /** Renvoie la case et sa position. */
    fun getTileCell(position: PositionGrid.Position): TileCell =
        TileCell(get(position), position)

    /** Produit une copie indépendante de cette grille. */
    fun clone(): GameField {
        val result = GameField(columnsSize, rowSize)
        for (row in 0 until rowSize) {
            for (column in 0 until columnsSize) result[column, row] = this[column, row]
        }
        return result
    }

    /** Renvoie la notation texte de toutes les lignes, sans retour final. */
    override fun toString(): String = rows.joinToString("\n")

    companion object {
        /** Lit une grille depuis sa notation texte, en ignorant indentation et lignes vides. */
        fun fromString(string: String): GameField {
            val parsedRows = string.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { line ->
                    require(line.startsWith("[") && line.endsWith("]")) { "Ligne de grille invalide : $line" }
                    val content = line.substring(1, line.length - 1).trim()
                    if (content.isEmpty()) emptyList() else content.split(",").map { token ->
                        Tile.getTile(token.trim())
                    }
                }
                .toList()
            require(parsedRows.isNotEmpty()) { "La grille ne peut pas être vide." }
            val width = parsedRows.first().size
            require(parsedRows.all { it.size == width }) { "Toutes les lignes doivent avoir la même taille." }
            val field = GameField(width, parsedRows.size)
            parsedRows.forEachIndexed { row, values ->
                values.forEachIndexed { column, tile -> field[column, row] = tile }
            }
            return field
        }
    }
}
