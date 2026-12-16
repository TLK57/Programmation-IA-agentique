package j4k.candycrush.math

import com.soywiz.korma.geom.Point
import kotlin.math.floor

/** Convertit des coordonnées de cases en coordonnées pixels et inversement. */
class PositionGrid(
    val x: Int = 0,
    val y: Int = 0,
    val columns: Int,
    val rows: Int,
    val tileSize: Int
) {
    /** Position d'une case dans la grille. */
    data class Position(val column: Int = 0, val row: Int = 0)

    init {
        require(columns >= 0 && rows >= 0 && tileSize > 0) { "Dimensions ou taille de case invalides." }
    }

    /** Renvoie le coin supérieur gauche d'une case en pixels. */
    fun getPosition(column: Int, row: Int): Point =
        Point((x + column * tileSize).toDouble(), (y + row * tileSize).toDouble())

    /** Renvoie la case qui contient le pixel indiqué. */
    fun getField(posX: Int, posY: Int): Position =
        Position(
            floor((posX - x).toDouble() / tileSize).toInt(),
            floor((posY - y).toDouble() / tileSize).toInt()
        )

    /** Vérifie qu'une position de case appartient à la grille. */
    fun isOnGrid(pos: Position): Boolean =
        pos.column in 0 until columns && pos.row in 0 until rows
}
