package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/**
 * Représente la grille de jeu à deux dimensions de [columnsSize] colonnes sur [rowSize] lignes.
 * Les cases sont initialisées à [Tile.Hole].
 */
class GameField(val columnsSize: Int, val rowSize: Int) {

    private val rows: Array<Row>

    init {
        require(columnsSize >= 0) { "Le nombre de colonnes doit être positif ou nul : $columnsSize" }
        require(rowSize >= 0) { "Le nombre de lignes doit être positif ou nul : $rowSize" }
        rows = Array(rowSize) { Row(columnsSize) }
    }

    /**
     * Renvoie le contenu de la case ([column], [row]), ou [Tile.OutOfSpace] si hors grille.
     */
    operator fun get(column: Int, row: Int): Tile =
        if (row in rows.indices) rows[row][column] else Tile.OutOfSpace

    /**
     * Renvoie le contenu de la case à la position [position], ou [Tile.OutOfSpace] si hors grille.
     */
    operator fun get(position: PositionGrid.Position): Tile =
        get(position.column, position.row)

    /**
     * Renvoie la ligne modifiable d'indice [row], ou [Row.outOfSpace] si hors grille.
     */
    operator fun get(row: Int): Row =
        if (row in rows.indices) rows[row] else Row.outOfSpace()

    /**
     * Renvoie la ligne modifiable d'indice [row], ou [Row.outOfSpace] si hors grille.
     */
    fun getRow(row: Int): Row = get(row)

    /**
     * Modifie le contenu de la case à la position [position] avec [value] si elle est dans la grille.
     */
    operator fun set(position: PositionGrid.Position, value: Tile) {
        set(position.column, position.row, value)
    }

    /**
     * Modifie le contenu de la case ([column], [row]) avec [value] si elle est dans la grille.
     */
    operator fun set(column: Int, row: Int, value: Tile) {
        if (row in rows.indices) {
            rows[row][column] = value
        }
    }

    /**
     * Renvoie la liste des cases de la colonne [column], de haut en bas.
     * Lève [IllegalArgumentException] si [column] est hors de la grille.
     */
    fun getColumn(column: Int): List<Tile> {
        require(column in 0 until columnsSize) { "Colonne hors grille : $column" }
        return List(rowSize) { row -> rows[row][column] }
    }

    /**
     * Renvoie un [TileCell] associant le contenu de la case ([column], [row]) à sa position.
     */
    fun getTileCell(column: Int = 0, row: Int = 0): TileCell =
        TileCell(get(column, row), PositionGrid.Position(column, row))

    /**
     * Renvoie un [TileCell] associant le contenu de la case [position] à sa position.
     */
    fun getTileCell(position: PositionGrid.Position): TileCell =
        TileCell(get(position), position)

    /**
     * Renvoie une copie indépendante de cette grille.
     */
    fun clone(): GameField {
        val copy = GameField(columnsSize, rowSize)
        for (row in rows.indices) {
            for (column in 0 until columnsSize) {
                copy.rows[row][column] = rows[row][column]
            }
        }
        return copy
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameField) return false
        return columnsSize == other.columnsSize &&
            rowSize == other.rowSize &&
            rows.contentEquals(other.rows)
    }

    override fun hashCode(): Int {
        var result = columnsSize
        result = 31 * result + rowSize
        result = 31 * result + rows.contentHashCode()
        return result
    }

    /**
     * Renvoie la notation texte de la grille, une ligne par ligne de texte séparée par `\n`.
     */
    override fun toString(): String =
        rows.joinToString("\n") { it.toString() }

    companion object {
        /**
         * Construit une grille à partir de sa notation texte en ignorant l'indentation,
         * les espaces autour des éléments et les lignes vides.
         */
        fun fromString(string: String): GameField {
            val lines = string.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (lines.isEmpty()) {
                return GameField(0, 0)
            }

            val parsedRows = lines.map { parseRowLine(it) }
            val columnCount = parsedRows.first().size
            require(parsedRows.all { it.size == columnCount }) {
                "Toutes les lignes de la grille doivent avoir la même longueur"
            }

            val field = GameField(columnsSize = columnCount, rowSize = parsedRows.size)
            for (row in parsedRows.indices) {
                for (column in 0 until columnCount) {
                    field[column, row] = parsedRows[row][column]
                }
            }
            return field
        }

        private fun parseRowLine(line: String): List<Tile> {
            require(line.startsWith("[") && line.endsWith("]")) {
                "Format de ligne invalide : '$line'"
            }
            val content = line.substring(1, line.length - 1).trim()
            if (content.isEmpty()) {
                return emptyList()
            }
            return content.split(",").map { token -> Tile.getTile(token.trim()) }
        }
    }
}
