package j4k.candycrush.ui

import com.soywiz.korge.input.onClick
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.container
import com.soywiz.korge.view.ninePatch
import com.soywiz.korge.view.position
import com.soywiz.korge.view.solidRect
import com.soywiz.korge.view.text
import com.soywiz.korim.color.RGBA
import com.soywiz.korim.text.TextAlignment

/**
 * Écran de fin (EF-30) : une fenêtre centrée par-dessus la grille, avec « Bravo ! » ou « Perdu ! »
 * et les boutons « Rejouer » et « Nouvelle grille ». Un voile couvre tout l'écran pour que la grille
 * ne reçoive plus les gestes.
 */
class EndScreen(
    assets: GameAssets,
    won: Boolean,
    onReplay: () -> Unit,
    onNewGrid: () -> Unit,
) : Container() {

    init {
        solidRect(ScreenLayout.VIRTUAL_WIDTH.toDouble(), ScreenLayout.VIRTUAL_HEIGHT.toDouble(), VEIL_COLOR)

        val left = (ScreenLayout.VIRTUAL_WIDTH - BOX_WIDTH) / 2
        val top = (ScreenLayout.VIRTUAL_HEIGHT - BOX_HEIGHT) / 2
        val centerX = ScreenLayout.VIRTUAL_WIDTH / 2.0
        ninePatch(assets.messageBox, BOX_WIDTH, BOX_HEIGHT).position(left, top)
        text(
            if (won) WIN_TITLE else LOSE_TITLE,
            textSize = TITLE_TEXT_SIZE,
            font = assets.bigFont,
            alignment = TextAlignment.MIDDLE_CENTER,
        ).position(centerX, top + TITLE_OFFSET)

        addButton(assets, REPLAY_LABEL, centerX, top + FIRST_BUTTON_OFFSET, onReplay)
        addButton(assets, NEW_GRID_LABEL, centerX, top + FIRST_BUTTON_OFFSET + BUTTON_SPACING, onNewGrid)
    }

    private fun addButton(assets: GameAssets, label: String, centerX: Double, centerY: Double, action: () -> Unit) {
        container {
            ninePatch(assets.button, BUTTON_WIDTH, BUTTON_HEIGHT).position(-BUTTON_WIDTH / 2, -BUTTON_HEIGHT / 2)
            text(label, textSize = BUTTON_TEXT_SIZE, font = assets.smallFont, alignment = TextAlignment.MIDDLE_CENTER)
            position(centerX, centerY)
            onClick { action() }
        }
    }

    private companion object {
        const val WIN_TITLE = "Bravo !"
        const val LOSE_TITLE = "Perdu !"
        const val REPLAY_LABEL = "Rejouer"
        const val NEW_GRID_LABEL = "Nouvelle grille"

        val VEIL_COLOR = RGBA(0, 0, 0, 60)
        const val BOX_WIDTH = 440.0
        const val BOX_HEIGHT = 380.0
        const val TITLE_OFFSET = 75.0
        const val TITLE_TEXT_SIZE = 80.0
        const val BUTTON_WIDTH = 290.0
        const val BUTTON_HEIGHT = 92.0
        const val BUTTON_TEXT_SIZE = 48.0
        const val FIRST_BUTTON_OFFSET = 195.0
        const val BUTTON_SPACING = 110.0
    }
}
