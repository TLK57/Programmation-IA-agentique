package j4k.candycrush.input

import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot

/** Un geste reconnu : échanger la case [from] avec la case voisine [to]. */
data class Swipe(val from: Position, val to: Position)

/**
 * Transforme les gestes du pointeur (souris ou toucher, en pixels) en demandes d'échange (EF-01, EF-02).
 * Le geste est retenu dès que le pointeur s'éloigne d'au moins une taille de case du point de départ,
 * ou quand il est relâché ; la case d'arrivée est celle sous le pointeur à cet instant.
 */
class SwipeDetector(private val grid: PositionGrid) {

    private var startX = 0.0
    private var startY = 0.0
    private var startCell: Position? = null

    /** Vrai si un geste est en cours (pointeur appuyé sur une case de la grille). */
    val isTracking: Boolean get() = startCell != null

    /** Début du geste en `(x, y)` : n'est suivi que s'il commence sur une case de la grille. */
    fun press(x: Double, y: Double) {
        val cell = cellAt(x, y)
        startCell = cell.takeIf { grid.isOnGrid(it) }
        startX = x
        startY = y
    }

    /** Pointeur déplacé en `(x, y)` : renvoie l'échange demandé dès qu'il est assez loin, sinon `null`. */
    fun drag(x: Double, y: Double): Swipe? {
        if (startCell == null || hypot(x - startX, y - startY) < grid.tileSize) return null
        return finish(x, y)
    }

    /** Pointeur relâché en `(x, y)` : renvoie l'échange demandé, ou `null` si le geste est ignoré. */
    fun release(x: Double, y: Double): Swipe? = if (startCell == null) null else finish(x, y)

    /** Abandonne le geste en cours. */
    fun cancel() {
        startCell = null
    }

    private fun finish(x: Double, y: Double): Swipe? {
        val from = startCell ?: return null
        startCell = null
        val to = cellAt(x, y)
        val isNeighbour = abs(from.column - to.column) + abs(from.row - to.row) == 1
        return if (grid.isOnGrid(to) && isNeighbour) Swipe(from, to) else null
    }

    private fun cellAt(x: Double, y: Double): Position =
        grid.getField(floor(x).toInt(), floor(y).toInt())
}
