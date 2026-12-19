package j4k.candycrush.math

import com.soywiz.korma.geom.Point

/**
 * Convertit entre coordonnées de cases de la grille et coordonnées en pixels à l'écran.
 */
class PositionGrid(
    val x: Int = 0,
    val y: Int = 0,
    val columns: Int,
    val rows: Int,
    val tileSize: Int
) {
    /**
     * Représente une position discrète ([column], [row]) dans la grille.
     */
    data class Position(
        val column: Int = 0,
        val row: Int = 0
    )

    /** Retourne le coin supérieur gauche en pixels de la case ([column], [row]). */
    fun getPosition(column: Int, row: Int): Point =
        Point(x + column * tileSize, y + row * tileSize)

    /** Retourne la case de grille contenant le pixel ([posX], [posY]). */
    fun getField(posX: Int, posY: Int): Position {
        require(tileSize > 0) { "La taille d'une case doit être strictement positive : $tileSize" }
        val column = floorDiv(posX - x, tileSize)
        val row = floorDiv(posY - y, tileSize)
        return Position(column, row)
    }

    /** Indique si la position [pos] se trouve à l'intérieur des bornes de la grille. */
    fun isOnGrid(pos: Position): Boolean =
        pos.column in 0 until columns && pos.row in 0 until rows

    private fun floorDiv(dividend: Int, divisor: Int): Int {
        var quotient = dividend / divisor
        if ((dividend xor divisor) < 0 && quotient * divisor != dividend) {
            quotient--
        }
        return quotient
    }
}
