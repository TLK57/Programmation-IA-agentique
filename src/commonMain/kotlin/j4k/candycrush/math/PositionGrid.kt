package j4k.candycrush.math

import com.soywiz.korma.geom.Point

/**
 * Convertit les coordonnées entre indices de cases (colonne, ligne) et coordonnées en pixels à l'écran.
 */
class PositionGrid(
    val x: Int = 0,
    val y: Int = 0,
    val columns: Int,
    val rows: Int,
    val tileSize: Int
) {
    /** Coordonnées discrètes (colonne, ligne) dans la grille. */
    data class Position(
        val column: Int = 0,
        val row: Int = 0
    )

    /** Renvoie le coin haut-gauche en pixels de la case ([column], [row]). */
    fun getPosition(column: Int, row: Int): Point =
        Point(x + column * tileSize, y + row * tileSize)

    /** Renvoie le coin haut-gauche en pixels de [position]. */
    fun getPosition(position: Position): Point =
        getPosition(position.column, position.row)

    /** Renvoie la case contenant le pixel ([posX], [posY]) par division entière relative. */
    fun getField(posX: Int, posY: Int): Position {
        val col = Math.floorDiv(posX - x, tileSize)
        val row = Math.floorDiv(posY - y, tileSize)
        return Position(col, row)
    }

    /** Vérifie si [pos] se trouve à l'intérieur des bornes de la grille. */
    fun isOnGrid(pos: Position): Boolean =
        pos.column in 0 until columns && pos.row in 0 until rows
}
