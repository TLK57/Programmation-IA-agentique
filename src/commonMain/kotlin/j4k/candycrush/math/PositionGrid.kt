package j4k.candycrush.math

import com.soywiz.korma.geom.Point

/**
 * Correspondance entre les cases de la grille et les pixels à l'écran : grille de [columns] × [rows]
 * cases de [tileSize] pixels, dont le coin haut-gauche est en `(x, y)`.
 */
class PositionGrid(val x: Int = 0, val y: Int = 0, val columns: Int, val rows: Int, val tileSize: Int) {

    /** Une case de la grille, repérée par sa colonne (0 à gauche) et sa ligne (0 en haut). */
    data class Position(val column: Int = 0, val row: Int = 0)

    /** Coin haut-gauche de la case `(column, row)` en pixels, sans vérifier que la case existe. */
    fun getPosition(column: Int, row: Int): Point =
        Point((x + column * tileSize).toDouble(), (y + row * tileSize).toDouble())

    /** Case qui contient le pixel `(posX, posY)` (division entière, arrondie vers le bas). */
    fun getField(posX: Int, posY: Int): Position =
        Position((posX - x).floorDiv(tileSize), (posY - y).floorDiv(tileSize))

    /** Vrai si [pos] désigne une case de la grille. */
    fun isOnGrid(pos: Position): Boolean = pos.column in 0 until columns && pos.row in 0 until rows
}
