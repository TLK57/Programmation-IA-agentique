package j4k.candycrush.math

import com.soywiz.korma.geom.Point

/** Maps grid cells to screen coordinates. */
class PositionGrid(val x: Int = 0, val y: Int = 0, val columns: Int, val rows: Int, val tileSize: Int) {
    /** A zero-based cell coordinate. */
    data class Position(val column: Int = 0, val row: Int = 0)
    /** Returns the top-left pixel of a cell. */
    fun getPosition(column: Int, row: Int): Point = Point(x + column * tileSize, y + row * tileSize)
    /** Converts a pixel coordinate to a cell coordinate. */
    fun getField(posX: Int, posY: Int): Position = Position((posX - x) / tileSize, (posY - y) / tileSize)
    /** Checks whether a cell belongs to this grid. */
    fun isOnGrid(pos: Position): Boolean = pos.column in 0 until columns && pos.row in 0 until rows
}
