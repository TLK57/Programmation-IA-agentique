package j4k.candycrush.view

import com.soywiz.korge.input.mouse
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Text
import com.soywiz.korge.view.alpha
import com.soywiz.korge.view.container
import com.soywiz.korge.view.ninePatch
import com.soywiz.korge.view.solidRect
import com.soywiz.korge.view.text
import com.soywiz.korge.view.xy
import com.soywiz.korim.color.Colors
import com.soywiz.korim.text.TextAlignment
import j4k.candycrush.GameStatus

/**
 * Fenêtre centrée de fin de niveau affichant le verdict (« Bravo ! » ou « Perdu ! »)
 * ainsi que les boutons « Rejouer » et « Nouvelle grille » (EF-30).
 */
class EndDialog(
    root: Container,
    private val resources: GameResources,
    private val onReplay: () -> Unit,
    private val onNewGrid: () -> Unit
) {
    private val overlayContainer: Container = root.container().apply {
        visible = false
    }
    private val titleText: Text

    /** Indique si l'écran de fin est actuellement visible. */
    val isVisible: Boolean
        get() = overlayContainer.visible

    init {
        // Voile sombre bloquant les gestes sur la grille en arrière-plan
        overlayContainer.solidRect(
            width = GameView.VIRTUAL_WIDTH.toDouble(),
            height = GameView.VIRTUAL_HEIGHT.toDouble(),
            color = Colors.BLACK
        ).apply {
            alpha(BACKDROP_ALPHA)
            mouse {
                onDown { it.stopPropagation() }
                onClick { it.stopPropagation() }
            }
        }

        val boxX = (GameView.VIRTUAL_WIDTH - BOX_WIDTH) / 2.0
        val boxY = (GameView.VIRTUAL_HEIGHT - BOX_HEIGHT) / 2.0
        val panel = overlayContainer.container().apply {
            xy(boxX, boxY)
        }
        panel.ninePatch(resources.messageBoxNinePatch, BOX_WIDTH, BOX_HEIGHT)

        titleText = panel.text(
            text = VICTORY_TITLE,
            textSize = TITLE_FONT_SIZE,
            font = resources.largeFont,
            alignment = TextAlignment.TOP_CENTER
        ).apply {
            xy(BOX_WIDTH / 2.0, TITLE_Y)
        }

        val buttonX = (BOX_WIDTH - BUTTON_WIDTH) / 2.0
        createDialogButton(
            parent = panel,
            x = buttonX,
            y = REPLAY_BUTTON_Y,
            label = "Rejouer",
            onClickAction = onReplay
        )
        createDialogButton(
            parent = panel,
            x = buttonX,
            y = NEW_GRID_BUTTON_Y,
            label = "Nouvelle grille",
            onClickAction = onNewGrid
        )
    }

    /**
     * Affiche la fenêtre de fin adaptée au statut [status] ([GameStatus.WON] ou [GameStatus.LOST]).
     */
    fun show(status: GameStatus) {
        if (status == GameStatus.PLAYING) return
        titleText.text = if (status == GameStatus.WON) VICTORY_TITLE else DEFEAT_TITLE
        overlayContainer.visible = true
    }

    /**
     * Ferme la fenêtre de fin de niveau.
     */
    fun hide() {
        overlayContainer.visible = false
    }

    private fun createDialogButton(
        parent: Container,
        x: Double,
        y: Double,
        label: String,
        onClickAction: () -> Unit
    ) {
        val button = parent.container().apply {
            xy(x, y)
        }
        button.ninePatch(resources.buttonNinePatch, BUTTON_WIDTH, BUTTON_HEIGHT)
        button.text(
            text = label,
            textSize = BUTTON_FONT_SIZE,
            font = resources.smallFont,
            alignment = TextAlignment.MIDDLE_CENTER
        ).apply {
            xy(BUTTON_WIDTH / 2.0, BUTTON_HEIGHT / 2.0)
        }

        button.mouse {
            onOver { button.alpha = BUTTON_HOVER_ALPHA }
            onOut { button.alpha = 1.0 }
            onDown {
                it.stopPropagation()
                button.alpha = BUTTON_PRESS_ALPHA
            }
            onUp { button.alpha = 1.0 }
            onClick {
                it.stopPropagation()
                button.alpha = 1.0
                onClickAction()
            }
        }
    }

    companion object {
        private const val VICTORY_TITLE = "Bravo !"
        private const val DEFEAT_TITLE = "Perdu !"

        private const val BACKDROP_ALPHA = 0.45
        private const val BOX_WIDTH = 460.0
        private const val BOX_HEIGHT = 390.0
        private const val TITLE_Y = 36.0
        private const val TITLE_FONT_SIZE = 68.0

        private const val BUTTON_WIDTH = 330.0
        private const val BUTTON_HEIGHT = 86.0
        private const val BUTTON_FONT_SIZE = 34.0
        private const val REPLAY_BUTTON_Y = 148.0
        private const val NEW_GRID_BUTTON_Y = 256.0

        private const val BUTTON_HOVER_ALPHA = 0.9
        private const val BUTTON_PRESS_ALPHA = 0.75
    }
}
