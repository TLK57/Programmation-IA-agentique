package j4k.candycrush.view

import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onOut
import com.soywiz.korge.input.onOver
import com.soywiz.korge.input.onUp
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.addTo
import com.soywiz.korge.view.anchor
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.slice

/**
 * Bouton image avec états « normal », « survol » ([hover]) et « clic » ([pressed]) quand ces images existent.
 * [onPress] est appelé à chaque clic.
 */
class ImageButton(
    private var normal: Bitmap,
    private val hover: Bitmap?,
    private val pressed: Bitmap?,
    size: Double,
    private val onPress: () -> Unit,
) : Container() {

    private val image: Image = Image(normal).addTo(this)
    private var hovered = false

    init {
        image.anchor(0.5, 0.5)
        image.scale = size / maxOf(normal.width, normal.height)
        onOver { hovered = true; show(hover) }
        onOut { hovered = false; show(normal) }
        onDown { show(pressed ?: hover) }
        onUp { show(if (hovered) hover else normal) }
        onClick { onPress() }
    }

    /** Change l'image de l'état normal (par exemple sons activés / coupés) et l'affiche. */
    fun setNormalImage(bitmap: Bitmap) {
        normal = bitmap
        show(if (hovered) hover else normal)
    }

    private fun show(bitmap: Bitmap?) {
        image.bitmap = (bitmap ?: normal).slice()
    }
}
