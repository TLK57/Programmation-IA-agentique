package j4k.candycrush

import com.soywiz.korev.MouseEvent
import com.soywiz.korev.TouchEvent
import com.soywiz.korge.component.MouseComponent
import com.soywiz.korge.component.TouchComponent
import com.soywiz.korge.view.Stage
import com.soywiz.korge.view.Views
import com.soywiz.korma.geom.Point
import com.soywiz.korma.geom.distanceTo

/** Relaye les glissements souris et tactiles en coordonnées de la scène. */
internal class DragInput(
    override val view: Stage,
    private val minimumDistance: Double,
    private val isEnabled: () -> Boolean,
    private val onDrag: (Point, Point) -> Unit
) : MouseComponent, TouchComponent {
    private var mouseStart: Point? = null

    override fun onMouseEvent(views: Views, event: MouseEvent) {
        when (event.type) {
            MouseEvent.Type.DOWN -> {
                mouseStart = if (isEnabled()) event.toLocalPoint() else null
            }
            MouseEvent.Type.DRAG, MouseEvent.Type.MOVE -> {
                val start = mouseStart ?: return
                if (!isEnabled()) {
                    mouseStart = null
                    return
                }
                val end = event.toLocalPoint()
                if (start.distanceTo(end) >= minimumDistance) {
                    mouseStart = null
                    onDrag(start, end)
                }
            }
            MouseEvent.Type.UP -> {
                val start = mouseStart ?: return
                mouseStart = null
                if (isEnabled()) onDrag(start, event.toLocalPoint())
            }
            else -> Unit
        }
    }

    override fun onTouchEvent(views: Views, event: TouchEvent) {
        when (event.type) {
            TouchEvent.Type.END -> {
                if (!isEnabled()) return
                val touch = event.touches.firstOrNull() ?: return
                onDrag(touch.start.toLocalPoint(), touch.current.toLocalPoint())
            }
            else -> Unit
        }
    }

    private fun MouseEvent.toLocalPoint(): Point =
        view.globalToLocalXY(x, y, Point())

    private fun com.soywiz.korma.geom.IPoint.toLocalPoint(): Point =
        view.globalToLocalXY(x.toDouble(), y.toDouble(), Point())
}
