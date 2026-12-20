package j4k.candycrush.math

import com.soywiz.korma.geom.Point

/** Convertit des coordonnées de grille en coordonnées pixels. */
class PositionGrid(val x: Int = 0, val y: Int = 0, val columns: Int, val rows: Int, val tileSize: Int) {
    /** Position d'une case dans la grille. */
    data class Position(val column: Int = 0, val row: Int = 0)

    /** Renvoie le coin supérieur gauche d'une case en pixels. */
    fun getPosition(column: Int, row: Int): Point = Point((x + column * tileSize).toDouble(), (y + row * tileSize).toDouble())

    /** Renvoie la case contenant le pixel indiqué. */
    fun getField(posX: Int, posY: Int): Position = Position((posX - x) / tileSize, (posY - y) / tileSize)

    /** Indique si la position appartient à la grille. */
    fun isOnGrid(pos: Position): Boolean = pos.column in 0 until columns && pos.row in 0 until rows
}
