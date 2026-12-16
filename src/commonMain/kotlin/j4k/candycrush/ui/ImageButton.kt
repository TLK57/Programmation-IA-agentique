package j4k.candycrush.ui

import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onOut
import com.soywiz.korge.input.onOver
import com.soywiz.korge.input.onUp
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.image
import com.soywiz.korge.view.scale
import com.soywiz.korim.bitmap.BmpSlice

/**
 * Bouton fait d'une image, de [size] pixels de large, centré sur sa position.
 * Il affiche [hover] au survol et [pressed] pendant le clic quand ces images sont fournies (EF-35).
 */
class ImageButton(
    private var normal: BmpSlice,
    private val hover: BmpSlice? = null,
    private val pressed: BmpSlice? = null,
    size: Double,
    onClick: () -> Unit,
) : Container() {

    private val image: Image = image(normal, anchorX = 0.5, anchorY = 0.5).scale(size / normal.width)
    private var isOver = false

    init {
        onOver { isOver = true; refresh() }
        onOut { isOver = false; refresh() }
        onDown { pressed?.let { image.bitmap = it } }
        onUp { refresh() }
        onClick { onClick() }
    }

    /** Change l'image normale du bouton (par exemple son activé / coupé). */
    fun setNormalImage(slice: BmpSlice) {
        normal = slice
        refresh()
    }

    private fun refresh() {
        image.bitmap = if (isOver) hover ?: normal else normal
    }
}
