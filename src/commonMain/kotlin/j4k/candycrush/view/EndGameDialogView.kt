package j4k.candycrush.view

import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onOut
import com.soywiz.korge.input.onOver
import com.soywiz.korge.input.onUp
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.Text
import com.soywiz.korge.view.anchor
import com.soywiz.korge.view.centerOn
import com.soywiz.korge.view.filter.ColorMatrixFilter
import com.soywiz.korge.view.filter.filter
import com.soywiz.korge.view.image
import com.soywiz.korge.view.ninePatch
import com.soywiz.korge.view.position
import com.soywiz.korge.view.solidRect
import com.soywiz.korge.view.text
import com.soywiz.korim.bitmap.slice
import com.soywiz.korim.color.Colors
import com.soywiz.korim.color.RGBA
import com.soywiz.korim.text.TextAlignment
import com.soywiz.korma.geom.Matrix3D

/**
 * Fenêtre modale affichée en fin de partie (victoire ou défaite) avec les boutons
 * « Rejouer » et « Nouvelle grille ».
 */
class EndGameDialogView(
    private val resources: CandyResources,
    virtualWidth: Double,
    virtualHeight: Double,
    private val onReplay: () -> Unit,
    private val onNewGrid: () -> Unit
) : Container() {

    private val titleText: Text

    init {
        visible = false

        // Fond semi-transparent interceptant tous les clics sur la scène sous-jacente
        solidRect(virtualWidth, virtualHeight, RGBA(0, 0, 0, 120)) {
            onClick { /* Bloque la propagation vers la grille et le menu */ }
        }

        val boxX = (virtualWidth - DIALOG_WIDTH) / 2.0
        val boxY = (virtualHeight - DIALOG_HEIGHT) / 2.0

        val boxContainer = Container().apply {
            position(boxX, boxY)
        }
        addChild(boxContainer)

        boxContainer.ninePatch(resources.messageBox, DIALOG_WIDTH, DIALOG_HEIGHT)

        titleText = boxContainer.text(
            text = "Bravo !",
            textSize = TITLE_TEXT_SIZE,
            font = resources.largeFont,
            alignment = TextAlignment.MIDDLE_CENTER
        ) {
            position(DIALOG_WIDTH / 2.0, 74.0)
        }

        createActionButton(
            parent = boxContainer,
            label = "Rejouer",
            textSize = 38.0,
            centerY = 205.0,
            onAction = onReplay
        )

        createActionButton(
            parent = boxContainer,
            label = "Nouvelle grille",
            textSize = 28.0,
            centerY = 300.0,
            onAction = onNewGrid
        )
    }

    /** Affiche l'écran de fin adapté à l'issue de la partie ([won]). */
    fun show(won: Boolean) {
        titleText.text = if (won) "Bravo !" else "Perdu !"
        visible = true
    }

    /** Masque l'écran de fin. */
    fun hide() {
        visible = false
    }

    private fun createActionButton(
        parent: Container,
        label: String,
        textSize: Double,
        centerY: Double,
        onAction: () -> Unit
    ) {
        val buttonContainer = Container().apply {
            position(DIALOG_WIDTH / 2.0, centerY)
        }
        parent.addChild(buttonContainer)

        val bg: Image = buttonContainer.image(resources.buttonImage.slice()) {
            anchor(0.5, 0.5)
            scaledWidth = BUTTON_WIDTH
            scaledHeight = BUTTON_HEIGHT
        }

        buttonContainer.text(
            text = label,
            textSize = textSize,
            font = resources.smallFont
        ) {
            filter = ColorMatrixFilter(WHITE_TEXT_MATRIX)
            centerOn(bg)
        }

        buttonContainer.onOver {
            bg.colorMul = RGBA(255, 230, 230, 255)
        }
        buttonContainer.onOut {
            bg.colorMul = Colors.WHITE
            buttonContainer.scale = 1.0
        }
        buttonContainer.onDown {
            buttonContainer.scale = 0.96
        }
        buttonContainer.onUp {
            buttonContainer.scale = 1.0
        }
        buttonContainer.onClick {
            onAction()
        }
    }

    companion object {
        private const val DIALOG_WIDTH = 440.0
        private const val DIALOG_HEIGHT = 380.0
        private const val BUTTON_WIDTH = 276.0
        private const val BUTTON_HEIGHT = 82.0
        private const val TITLE_TEXT_SIZE = 62.0
        private val WHITE_TEXT_MATRIX = Matrix3D().apply {
            setRows(
                0f, 0f, 0f, 1f,
                0f, 0f, 0f, 1f,
                0f, 0f, 0f, 1f,
                0f, 0f, 0f, 1f
            )
        }
    }
}
