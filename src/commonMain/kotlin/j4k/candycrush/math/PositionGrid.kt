package j4k.candycrush.math

import com.soywiz.korma.geom.Point

/**
 * Convertit des positions de cases en coordonnées pixels et inversement.
 *
 * @param x coordonnée horizontale du coin supérieur gauche
 * @param y coordonnée verticale du coin supérieur gauche
 * @param columns nombre de colonnes
 * @param rows nombre de lignes
 * @param tileSize taille d'une case en pixels
 */
class PositionGrid(
    val x: Int = 0,
    val y: Int = 0,
    val columns: Int,
    val rows: Int,
    val tileSize: Int
) {
    /** Position d'une case, indexée à partir de zéro. */
    /** Coordonnées colonne-ligne d'une case. */
    data class Position(val column: Int = 0, val row: Int = 0)

    /** Renvoie le coin haut-gauche de la case en coordonnées pixels. */
    fun getPosition(column: Int, row: Int): Point =
        Point((x + column * tileSize).toDouble(), (y + row * tileSize).toDouble())

    /** Renvoie la case contenant le pixel indiqué. */
    fun getField(posX: Int, posY: Int): Position =
        Position((posX - x) / tileSize, (posY - y) / tileSize)

    /** Indique si la position appartient à la grille. */
    fun isOnGrid(pos: Position): Boolean =
        pos.column >= 0 && pos.column < columns && pos.row >= 0 && pos.row < rows

}
