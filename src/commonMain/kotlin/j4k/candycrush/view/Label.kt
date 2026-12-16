package j4k.candycrush.view

import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Text
import com.soywiz.korge.view.position
import com.soywiz.korge.view.text
import com.soywiz.korim.font.BitmapFont

/** Alignement à gauche (ou en haut). */
const val ALIGN_START = 0.0

/** Alignement au centre. */
const val ALIGN_CENTER = 0.5

/** Alignement à droite (ou en bas). */
const val ALIGN_END = 1.0

/**
 * Texte en police bitmap ancré sur un point : la fraction ([ratioX], [ratioY]) de sa taille est placée en
 * `(anchorX, anchorY)`, et le texte est réaligné à chaque changement de valeur (centré, aligné à droite…).
 */
class Label(
    parent: Container,
    font: BitmapFont,
    textSize: Double,
    var anchorX: Double,
    var anchorY: Double,
    private val ratioX: Double = ALIGN_START,
    private val ratioY: Double = ALIGN_START,
    initial: String = "",
) {
    /** La vue KorGE du texte (pour l'animer : transparence, position…). */
    val view: Text = parent.text(initial, textSize, font = font)

    init {
        realign()
    }

    /** Le texte affiché. */
    var value: String
        get() = view.text
        set(newValue) {
            view.text = newValue
            realign()
        }

    /** Replace le texte sur son point d'ancrage. */
    fun realign() {
        val bounds = view.getLocalBounds()
        view.position(anchorX - bounds.x - bounds.width * ratioX, anchorY - bounds.y - bounds.height * ratioY)
    }
}
