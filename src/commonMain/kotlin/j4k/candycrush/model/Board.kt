package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid

/** A candy, blocker, empty cell, or out-of-bounds marker. */
enum class Tile {
    A, B, C, D, E, Wall, Hole, OutOfSpace;
    /** True for candy values. */
    fun isTile() = this in A..E
    /** True for non-candy values. */
    fun isNotTile() = !isTile()
    /** True only for an empty cell. */
    fun isHole() = this == Hole
    /** Short notation used in level strings. */
    fun shortName() = when (this) { Wall -> "W"; Hole -> "H"; OutOfSpace -> "O"; else -> name }
    companion object {
        /** Parses a notation character. */
        fun getTile(shortName: String): Tile = when (shortName.trim().uppercase()) {
            "A" -> A; "B" -> B; "C" -> C; "D" -> D; "E" -> E; "W" -> Wall; "H" -> Hole; "O" -> OutOfSpace
            else -> throw IllegalArgumentException("Unknown tile: $shortName")
        }
        /** Picks a random candy. */
        fun randomTile(): Tile = values().take(5).random()
    }
}

/** Tile and its grid location. */
data class TileCell(val tile: Tile, val position: PositionGrid.Position)

/** Mutable row of cells. */
class Row {
    private val cells: MutableList<Tile>
    constructor(rowSize: Int) { require(rowSize >= 0); cells = MutableList(rowSize) { Tile.Hole } }
    constructor(vararg tiles: Tile) { cells = tiles.toMutableList() }
    operator fun get(column: Int): Tile = cells.getOrElse(column) { Tile.OutOfSpace }
    operator fun set(column: Int, tile: Tile) { if (column in cells.indices) cells[column] = tile }
    operator fun set(column: Int, tileShortName: String) { this[column] = Tile.getTile(tileShortName) }
    fun size() = cells.size
    override fun equals(other: Any?) = other is Row && cells == other.cells
    override fun hashCode() = cells.hashCode()
    override fun toString() = cells.joinToString(prefix = "[", postfix = "]") { it.shortName() }
    companion object { fun outOfSpace() = Row(Tile.OutOfSpace) }
}

/** Rectangular mutable game grid. */
class GameField(val columnsSize: Int, val rowSize: Int) {
    private val rows = MutableList(rowSize) { Row(columnsSize) }
    operator fun get(column: Int, row: Int): Tile = if (row in rows.indices) rows[row][column] else Tile.OutOfSpace
    operator fun get(position: PositionGrid.Position) = get(position.column, position.row)
    operator fun get(row: Int): Row = getRow(row)
    fun getRow(row: Int): Row = rows.getOrElse(row) { Row.outOfSpace() }
    operator fun set(position: PositionGrid.Position, value: Tile) { set(position.column, position.row, value) }
    operator fun set(column: Int, row: Int, value: Tile) { if (row in rows.indices) rows[row][column] = value }
    fun getColumn(column: Int): List<Tile> { require(column in 0 until columnsSize); return (0 until rowSize).map { get(column, it) } }
    fun getTileCell(column: Int = 0, row: Int = 0) = TileCell(get(column, row), PositionGrid.Position(column, row))
    fun getTileCell(position: PositionGrid.Position) = TileCell(get(position), position)
    fun clone(): GameField = fromString(toString())
    override fun toString() = (0 until rowSize).joinToString("\n") { rows[it].toString() }
    companion object {
        /** Parses bracketed rows of short tile names. */
        fun fromString(string: String): GameField {
            val parsed = string.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { line ->
                require(line.startsWith("[") && line.endsWith("]")) { "Invalid row: $line" }
                val body = line.substring(1, line.length - 1).trim()
                if (body.isEmpty()) emptyList() else body.split(',').map { Tile.getTile(it) }
            }
            require(parsed.isNotEmpty()) { "Grid must contain at least one row" }
            val width = parsed.first().size
            require(parsed.all { it.size == width }) { "Rows must have equal width" }
            return GameField(width, parsed.size).also { field -> parsed.forEachIndexed { y, row -> row.forEachIndexed { x, tile -> field[x, y] = tile } } }
        }
    }
}

/** Fixed level data and per-column candy reserve. */
class Level(levelData: String, reserveData: String? = null, val moves: Int = 42, val objectives: List<TileObjective> = listOf(TileObjective(Tile.A, 18), TileObjective(Tile.C, 22))) {
    val field: GameField = GameField.fromString(levelData)
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }
    /** Candy queue: lowest reserve entry in a column is consumed first. */
    fun getNextTile(column: Int): Tile {
        val r = reserve ?: return Tile.randomTile()
        require(column in 0 until r.columnsSize)
        for (row in r.rowSize - 1 downTo 0) if (r[column, row].isTile()) {
            val result = r[column, row]
            for (y in row downTo 1) r[column, y] = r[column, y - 1]
            r[column, 0] = Tile.Hole
            return result
        }
        return Tile.randomTile()
    }
    /** One collection target. */
    data class TileObjective(val tile: Tile, val goal: Int)
}
