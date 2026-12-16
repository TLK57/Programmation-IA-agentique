package j4k.candycrush.view

import com.soywiz.korge.input.onClick
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.container
import com.soywiz.korge.view.ninePatch
import com.soywiz.korge.view.position
import com.soywiz.korge.view.solidRect
import com.soywiz.korim.color.Colors

/** Largeur de la fenêtre de fin. */
private const val DIALOG_WIDTH = 460.0

/** Hauteur de la fenêtre de fin. */
private const val DIALOG_HEIGHT = 380.0

/** Largeur d'un bouton de la fenêtre de fin. */
private const val BUTTON_WIDTH = 340.0

/** Hauteur d'un bouton de la fenêtre de fin. */
private const val BUTTON_HEIGHT = 96.0

/** Taille du titre. */
private const val TITLE_TEXT_SIZE = 80.0

/** Taille du texte des boutons. */
private const val BUTTON_TEXT_SIZE = 44.0

/** Position verticale du titre dans la fenêtre. */
private const val TITLE_Y = 75.0

/** Position verticale du centre du premier bouton dans la fenêtre. */
private const val FIRST_BUTTON_Y = 185.0

/** Écart vertical entre les centres des deux boutons. */
private const val BUTTON_SPACING = 115.0

/**
 * Écran de fin (EF-30) : une fenêtre centrée par-dessus la grille, avec un titre (« Bravo ! » ou « Perdu ! »)
 * et deux boutons « Rejouer » et « Nouvelle grille ». Un voile invisible bloque les clics sur la grille.
 */
class EndDialog(parent: Container, private val assets: Assets, onReplay: () -> Unit, onNewGrid: () -> Unit) {

    private val root: Container = parent.container()
    private val title = run {
        root.solidRect(Layout.VIRTUAL_WIDTH.toDouble(), Layout.VIRTUAL_HEIGHT.toDouble(), Colors.TRANSPARENT_BLACK)
        val box = root.container()
        box.position((Layout.VIRTUAL_WIDTH - DIALOG_WIDTH) / 2, (Layout.VIRTUAL_HEIGHT - DIALOG_HEIGHT) / 2)
        box.ninePatch(assets.messageBox, DIALOG_WIDTH, DIALOG_HEIGHT)
        addButton(box, "Rejouer", FIRST_BUTTON_Y, onReplay)
        addButton(box, "Nouvelle grille", FIRST_BUTTON_Y + BUTTON_SPACING, onNewGrid)
        Label(box, assets.bigFont, TITLE_TEXT_SIZE, DIALOG_WIDTH / 2, TITLE_Y, ALIGN_CENTER, ALIGN_CENTER)
    }

    init {
        root.visible = false
    }

    /** Vrai si l'écran de fin est affiché. */
    val isShown: Boolean get() = root.visible

    /** Affiche l'écran de fin, avec « Bravo ! » si [won], « Perdu ! » sinon. */
    fun show(won: Boolean) {
        title.value = if (won) "Bravo !" else "Perdu !"
        root.visible = true
    }

    /** Ferme l'écran de fin. */
    fun hide() {
        root.visible = false
    }

    private fun addButton(box: Container, label: String, centerY: Double, onPress: () -> Unit) {
        val button = box.container()
        button.position((DIALOG_WIDTH - BUTTON_WIDTH) / 2, centerY - BUTTON_HEIGHT / 2)
        button.ninePatch(assets.button, BUTTON_WIDTH, BUTTON_HEIGHT)
        Label(button, assets.smallFont, BUTTON_TEXT_SIZE, BUTTON_WIDTH / 2, BUTTON_HEIGHT / 2, ALIGN_CENTER, ALIGN_CENTER, label)
        button.onClick { onPress() }
    }
}
