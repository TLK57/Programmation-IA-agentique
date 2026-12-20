package j4k.candycrush.math

import com.soywiz.korma.geom.Point

/**
 * Assure la correspondance entre les coordonnées en cases de la grille et les pixels à l'écran.
 *
 * @property x Abscisse en pixels du coin haut-gauche de la grille.
 * @property y Ordonnée en pixels du coin haut-gauche de la grille.
 * @property columns Nombre de colonnes de la grille.
 * @property rows Nombre de lignes de la grille.
 * @property tileSize Taille en pixels d'une case carrée.
 */
class PositionGrid(
    val x: Int = 0,
    val y: Int = 0,
    val columns: Int,
    val rows: Int,
    val tileSize: Int
) {
    /**
     * Représente une position `(column, row)` dans la grille.
     */
    data class Position(val column: Int = 0, val row: Int = 0)

    /**
     * Renvoie les coordonnées en pixels du coin haut-gauche de la case ([column], [row]),
     * sans vérifier que celle-ci appartient à la grille.
     */
    fun getPosition(column: Int, row: Int): Point =
        Point(x + column * tileSize, y + row * tileSize)

    /**
     * Renvoie la case contenant le pixel ([posX], [posY]) par division entière
     * des coordonnées relatives au coin haut-gauche de la grille.
     */
    fun getField(posX: Int, posY: Int): Position =
        Position(floorDiv(posX - x, tileSize), floorDiv(posY - y, tileSize))

    /**
     * Indique si la position [pos] se trouve à l'intérieur des bornes de la grille.
     */
    fun isOnGrid(pos: Position): Boolean =
        pos.column in 0 until columns && pos.row in 0 until rows

    private fun floorDiv(value: Int, divisor: Int): Int {
        var quotient = value / divisor
        if ((value xor divisor) < 0 && quotient * divisor != value) {
            quotient--
        }
        return quotient
    }
}
