package j4k.candycrush.ui

import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.mouse
import com.soywiz.korge.input.onUpAnywhere
import j4k.candycrush.math.PositionGrid.Position
import kotlin.math.hypot

/**
 * Geste « appuyer et glisser » sur la grille, à la souris comme au toucher (EF-01, EF-38).
 * Le geste est pris en compte dès que le pointeur s'est éloigné d'au moins une taille de case,
 * ou quand il est relâché ; la case d'arrivée est celle qui se trouve sous le pointeur à ce moment.
 *
 * @param isLocked vrai pendant les animations : les gestes commencés à ce moment sont ignorés (EF-06).
 * @param onSwipe appelé avec la case de départ et la case d'arrivée, toutes deux dans la grille.
 */
class SwipeInput(
    private val board: BoardView,
    private val isLocked: () -> Boolean,
    private val onSwipe: (from: Position, to: Position) -> Unit,
) {
    private var startCell: Position? = null
    private var startX = 0.0
    private var startY = 0.0

    /** Branche le geste sur la grille. */
    fun attach() {
        board.onDown { pointerDown(it.currentPosLocal.x, it.currentPosLocal.y) }
        board.mouse.moveAnywhere.add { pointerMove(it.currentPosLocal.x, it.currentPosLocal.y) }
        board.onUpAnywhere { finish(it.currentPosLocal.x, it.currentPosLocal.y) }
    }

    private fun pointerDown(x: Double, y: Double) {
        startCell = if (isLocked()) null else board.cellAt(x, y)
        startX = x
        startY = y
    }

    private fun pointerMove(x: Double, y: Double) {
        if (startCell == null) return
        if (hypot(x - startX, y - startY) >= board.positionGrid.tileSize) finish(x, y)
    }

    /** Termine le geste : un geste hors grille ou sur la même case est ignoré (EF-02). */
    private fun finish(x: Double, y: Double) {
        val from = startCell ?: return
        startCell = null
        val to = board.cellAt(x, y) ?: return
        if (to != from && !isLocked()) onSwipe(from, to)
    }
}
