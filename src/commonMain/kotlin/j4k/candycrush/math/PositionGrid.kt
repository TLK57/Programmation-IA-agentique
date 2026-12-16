package j4k.candycrush.math

import com.soywiz.korma.geom.Point

/**
 * Correspondance entre les cases de la grille et les pixels à l'écran.
 * Le coin haut-gauche de la grille est en ([x], [y]) et chaque case fait [tileSize] pixels de côté.
 */
class PositionGrid(
    val x: Int = 0,
    val y: Int = 0,
    val columns: Int,
    val rows: Int,
    val tileSize: Int,
) {

    /** Position d'une case dans la grille (colonne 0 à gauche, ligne 0 en haut). */
    data class Position(val column: Int = 0, val row: Int = 0)

    /** Coin haut-gauche de la case en pixels, sans vérifier que la case existe. */
    fun getPosition(column: Int, row: Int): Point =
        Point((x + column * tileSize).toDouble(), (y + row * tileSize).toDouble())

    /** Case qui contient le pixel ([posX], [posY]), par division entière. */
    fun getField(posX: Int, posY: Int): Position =
        Position((posX - x) / tileSize, (posY - y) / tileSize)

    /** Vrai si la position désigne une case de la grille. */
    fun isOnGrid(pos: Position): Boolean =
        pos.column in 0 until columns && pos.row in 0 until rows
}
