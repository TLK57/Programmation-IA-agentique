package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/**
 * Grille rectangulaire modifiable de cases.
 *
 * @param columnsSize nombre de colonnes
 * @param rowSize nombre de lignes
 */
class GameField(val columnsSize: Int, val rowSize: Int) {
    private val rows: List<Row>

    init {
        require(columnsSize >= 0) { "Le nombre de colonnes ne peut pas être négatif." }
        require(rowSize >= 0) { "Le nombre de lignes ne peut pas être négatif." }
        rows = List(rowSize) { Row(columnsSize) }
    }

    /** Renvoie la case aux coordonnées colonne-ligne ou [Tile.OutOfSpace]. */
    operator fun get(column: Int, row: Int): Tile = get(row)[column]

    /** Renvoie la case à la position indiquée ou [Tile.OutOfSpace]. */
    operator fun get(position: PositionGrid.Position): Tile =
        get(position.column, position.row)

    /** Renvoie une ligne modifiable, ou une ligne sentinelle hors de la grille. */
    operator fun get(row: Int): Row = getRow(row)

    /** Renvoie une ligne modifiable, ou une ligne sentinelle hors de la grille. */
    fun getRow(row: Int): Row = rows.getOrElse(row) { Row.outOfSpace() }

    /** Modifie la case à la position indiquée. */
    operator fun set(position: PositionGrid.Position, value: Tile) {
        set(position.column, position.row, value)
    }

    /** Modifie la case aux coordonnées colonne-ligne. */
    operator fun set(column: Int, row: Int, value: Tile) {
        require(column in 0 until columnsSize && row in 0 until rowSize) {
            "Position hors de la grille : ($column, $row)"
        }
        rows[row][column] = value
    }

    /** Renvoie les cases de la colonne de haut en bas. */
    fun getColumn(column: Int): List<Tile> {
        require(column in 0 until columnsSize) { "Colonne hors de la grille : $column" }
        return rows.map { it[column] }
    }

    /** Renvoie la case et sa position, aux coordonnées par défaut (0, 0). */
    fun getTileCell(column: Int = 0, row: Int = 0): TileCell =
        getTileCell(PositionGrid.Position(column, row))

    /** Renvoie la case et sa position. */
    fun getTileCell(position: PositionGrid.Position): TileCell =
        TileCell(get(position), position)

    /** Renvoie une copie indépendante de cette grille. */
    fun clone(): GameField {
        val copy = GameField(columnsSize, rowSize)
        for (row in 0 until rowSize) {
            for (column in 0 until columnsSize) {
                copy[column, row] = this[column, row]
            }
        }
        return copy
    }

    /** Renvoie la grille en notation texte, sans retour à la ligne final. */
    override fun toString(): String = rows.joinToString("\n")

    companion object {
        /** Construit une grille depuis sa notation texte. */
        fun fromString(string: String): GameField {
            val parsedRows = string.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { line ->
                    require(line.startsWith("[") && line.endsWith("]")) {
                        "Ligne de grille invalide : $line"
                    }
                    val content = line.substring(1, line.length - 1).trim()
                    require(content.isNotEmpty()) { "Une ligne de grille ne peut pas être vide." }
                    val tiles = content.split(',').map { token ->
                        val shortName = token.trim()
                        require(shortName.isNotEmpty()) { "Case vide dans la ligne : $line" }
                        Tile.getTile(shortName)
                    }
                    tiles
                }
                .toList()

            require(parsedRows.isNotEmpty()) { "La grille ne contient aucune ligne." }
            val columns = parsedRows.first().size
            require(parsedRows.all { it.size == columns }) { "Les lignes de la grille doivent avoir la même taille." }

            val field = GameField(columns, parsedRows.size)
            parsedRows.forEachIndexed { row, tiles ->
                tiles.forEachIndexed { column, tile -> field[column, row] = tile }
            }
            return field
        }
    }
}
