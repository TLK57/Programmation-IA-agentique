package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/** Applies match-three rules directly to a field. */
class GameMechanics(val field: GameField) {
    /** Exchanges two cells. */
    fun swapTiles(a: Position, b: Position) { val t = field[a]; field[a] = field[b]; field[b] = t }
    /** Checks whether a neighboring candy swap creates a match. */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (!inside(a) || !inside(b) || kotlin.math.abs(a.column-b.column) + kotlin.math.abs(a.row-b.row) != 1) return false
        if (!field[a].isTile() || !field[b].isTile()) return false
        swapTiles(a,b)
        val valid = isInRowWithThree(a) || isInRowWithThree(b)
        swapTiles(a,b)
        return valid
    }
    /** Replaces a cell with a hole. */
    fun removeTile(position: Position) { field[position] = Tile.Hole }
    /** Matching horizontal run containing the position. */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> = surroundings(pos, true)
    /** Matching vertical run containing the position. */
    fun getVerticalSurroundings(pos: Position): List<TileCell> = surroundings(pos, false)
    private fun surroundings(pos: Position, horizontal: Boolean): List<TileCell> {
        val tile = field[pos]
        if (!tile.isTile()) return listOf(field.getTileCell(pos))
        fun at(offset: Int) = if (horizontal) Position(pos.column + offset, pos.row) else Position(pos.column, pos.row + offset)
        var start = 0
        while (field[at(start - 1)] == tile) start--
        var end = 0
        while (field[at(end + 1)] == tile) end++
        return (start..end).map { field.getTileCell(at(it)) }
    }
    /** Whether the cell belongs to a run of at least three. */
    fun isInRowWithThree(pos: Position) = getHorizontalSurroundings(pos).size >= MIN_MATCH || getVerticalSurroundings(pos).size >= MIN_MATCH
    /** Vertical match followed by horizontal match; crossing cells appear twice. */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        if (!field[pos].isTile()) return emptyList()
        return getVerticalSurroundings(pos).takeIf { it.size >= MIN_MATCH }.orEmpty() + getHorizontalSurroundings(pos).takeIf { it.size >= MIN_MATCH }.orEmpty()
    }
    /** Finds the next candy that can fall into a hole in a column. */
    fun getNextDropMove(column: Int): Move? {
        require(column in 0 until field.columnsSize)
        for (targetRow in field.rowSize - 1 downTo 0) if (field[column,targetRow].isHole()) {
            for (tileRow in targetRow - 1 downTo 0) if (field[column,tileRow].isTile())
                return Move(Position(column,targetRow), Position(column,tileRow))
        }
        return null
    }
    /** Moves a candy into a target hole. */
    fun move(move: Move) { field[move.target] = field[move.tile]; field[move.tile] = Tile.Hole }
    /** Drops all candies in one column, preserving their order. */
    fun dropToGround(column: Int): List<Move> = buildList { while (true) { val move = getNextDropMove(column) ?: break; move(move); add(move) } }
    /** Drops all columns from left to right. */
    fun dropAllToGround(): List<Move> = (0 until field.columnsSize).flatMap { dropToGround(it) }
    /** Lists all holes in row-major order. */
    fun listEmptyCells(): List<Position> = (0 until field.rowSize).flatMap { y -> (0 until field.columnsSize).filter { field[it,y].isHole() }.map { Position(it,y) } }
    /** Creates insertion operations ordered bottom to top. */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> = listEmptyCells().map { InsertMove(it, tileStore(it.column)) }.sorted()
    /** Applies prepared insertions. */
    fun insert(moves: List<InsertMove>) { moves.forEach { field[it.target] = it.tile } }
    private fun inside(p: Position) = p.column in 0 until field.columnsSize && p.row in 0 until field.rowSize
    override fun toString() = field.toString()
    /** A candy movement from tile to target. */
    data class Move(val target: Position, val tile: Position)
    /** A candy insertion, naturally ordered from bottom to top. */
    data class InsertMove(val target: Position, val tile: Tile) : Comparable<InsertMove> {
        override fun compareTo(other: InsertMove): Int = compareValuesBy(other, this, { it.target.row }, { it.target.column })
    }
    companion object { private const val MIN_MATCH = 3 }
}
