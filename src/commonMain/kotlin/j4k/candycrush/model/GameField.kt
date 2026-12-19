package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/**
 * Grille bidimensionnelle de [columnsSize] colonnes et [rowSize] lignes,
 * initialisée avec des trous ([Tile.Hole]).
 */
class GameField(
    val columnsSize: Int,
    val rowSize: Int
) {
    private val rows: Array<Row>

    init {
        require(columnsSize >= 0) { "Le nombre de colonnes doit être positif ou nul : $columnsSize" }
        require(rowSize >= 0) { "Le nombre de lignes doit être positif ou nul : $rowSize" }
        rows = Array(rowSize) { Row(columnsSize) }
    }

    /** Retourne la case en ([column], [row]), ou [Tile.OutOfSpace] si hors grille. */
    operator fun get(column: Int, row: Int): Tile = getRow(row)[column]

    /** Retourne la case à [position], ou [Tile.OutOfSpace] si hors grille. */
    operator fun get(position: PositionGrid.Position): Tile = get(position.column, position.row)

    /** Retourne la ligne modifiable d'indice [row], ou [Row.outOfSpace] si hors grille. */
    operator fun get(row: Int): Row = getRow(row)

    /** Retourne la ligne modifiable d'indice [row], ou [Row.outOfSpace] si hors grille. */
    fun getRow(row: Int): Row {
        if (row !in 0 until rowSize) return Row.outOfSpace()
        return rows[row]
    }

    /** Place [value] à la position [position] si elle est dans la grille. */
    operator fun set(position: PositionGrid.Position, value: Tile) {
        set(position.column, position.row, value)
    }

    /** Place [value] en ([column], [row]) si les coordonnées sont dans la grille. */
    operator fun set(column: Int, row: Int, value: Tile) {
        if (row in 0 until rowSize && column in 0 until columnsSize) {
            rows[row][column] = value
        }
    }

    /**
     * Retourne la liste des cases de la colonne [column] de haut en bas.
     * Lève [IllegalArgumentException] si [column] est hors grille.
     */
    fun getColumn(column: Int): List<Tile> {
        require(column in 0 until columnsSize) {
            "Indice de colonne hors grille : $column (attendu dans 0 until $columnsSize)"
        }
        return (0 until rowSize).map { row -> rows[row][column] }
    }

    /** Retourne le [TileCell] correspondant aux coordonnées ([column], [row]). */
    fun getTileCell(column: Int = 0, row: Int = 0): TileCell =
        TileCell(get(column, row), PositionGrid.Position(column, row))

    /** Retourne le [TileCell] correspondant à [position]. */
    fun getTileCell(position: PositionGrid.Position): TileCell =
        getTileCell(position.column, position.row)

    /** Retourne une copie indépendante de cette grille. */
    fun clone(): GameField {
        val copy = GameField(columnsSize, rowSize)
        for (r in 0 until rowSize) {
            for (c in 0 until columnsSize) {
                copy[c, r] = rows[r][c]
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

    override fun toString(): String = rows.joinToString(separator = "\n") { it.toString() }

    companion object {
        /**
         * Construit un [GameField] à partir de sa notation texte.
         * Accepte les espaces optionnels autour des virgules et ignore les lignes vides et l'indentation.
         */
        fun fromString(string: String): GameField {
            val nonEmptyLines = string
                .lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toList()

            if (nonEmptyLines.isEmpty()) {
                return GameField(0, 0)
            }

            val parsedRows = nonEmptyLines.map { parseLine(it) }
            val cols = parsedRows.first().size
            require(parsedRows.all { it.size == cols }) {
                "Toutes les lignes de la grille doivent avoir le même nombre de colonnes"
            }

            val field = GameField(columnsSize = cols, rowSize = parsedRows.size)
            for (r in parsedRows.indices) {
                for (c in 0 until cols) {
                    field[c, r] = parsedRows[r][c]
                }
            }
            return field
        }

        private fun parseLine(line: String): List<Tile> {
            require(line.startsWith("[") && line.endsWith("]")) {
                "Format de ligne invalide (crochets attendus) : '$line'"
            }
            val inner = line.substring(1, line.length - 1).trim()
            if (inner.isEmpty()) return emptyList()
            return inner.split(",").map { token ->
                Tile.getTile(token.trim())
            }
        }
    }
}
