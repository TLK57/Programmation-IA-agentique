package j4k.candycrush.ui

import com.soywiz.korge.tween.get
import com.soywiz.korge.tween.tween
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.Text
import com.soywiz.korge.view.image
import com.soywiz.korge.view.position
import com.soywiz.korge.view.scale
import com.soywiz.korge.view.text
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.text.TextAlignment
import com.soywiz.korma.interpolation.Easing
import j4k.candycrush.GameSession

/**
 * Informations du haut de l'écran (EF-34) : coups restants, objectifs, score et bouton de réglages.
 */
class HudView(private val assets: GameAssets, session: GameSession) : Container() {

    private val movesText: Text
    private val objectiveTexts: List<Text>
    private val scoreText: Text

    /** Bouton de réglages (roue dentée), en haut à droite. */
    val settingsButton: Image

    init {
        image(assets.movesIcon, anchorX = 0.5, anchorY = 0.5)
            .scale(ICON_SIZE / assets.movesIcon.width)
            .position(MOVES_X, ICON_Y)
        movesText = counterText(MOVES_X)

        objectiveTexts = session.level.objectives.mapIndexed { index, objective ->
            val x = FIRST_OBJECTIVE_X + index * OBJECTIVE_SPACING
            assets.candies[objective.tile]?.let { candy ->
                image(candy, anchorX = 0.5, anchorY = 0.5)
                    .scale(ICON_SIZE / GameAssets.CANDY_SHEET_CELL)
                    .position(x, ICON_Y)
            }
            counterText(x)
        }

        scoreText = text("0", textSize = SCORE_TEXT_SIZE, font = assets.bigFont, alignment = TextAlignment.TOP_RIGHT)
            .position(SCORE_RIGHT_X, SCORE_Y)

        settingsButton = settingsImage(assets.settingsButton)
        update(session)
    }

    /** Met à jour les compteurs avec l'état de la partie. */
    fun update(session: GameSession) {
        movesText.text = session.movesLeft.toString()
        session.level.objectives.zip(objectiveTexts).forEach { (objective, text) ->
            text.text = session.remaining(objective).toString()
        }
        showScore(session.score)
    }

    /** Affiche le score [score] (mis à jour à chaque vague, EF-19). */
    fun showScore(score: Int) {
        scoreText.text = score.toString()
    }

    /** Affiche « x2 », « x3 »… en grand sous le score, puis l'efface (EF-21). */
    suspend fun showMultiplier(multiplier: Int) {
        val label = text(
            "x$multiplier",
            textSize = MULTIPLIER_TEXT_SIZE,
            font = assets.bigFont,
            alignment = TextAlignment.TOP_RIGHT,
        ).position(SCORE_RIGHT_X, MULTIPLIER_Y)
        label.tween(label::alpha[0.0], time = Timings.MULTIPLIER_POPUP, easing = Easing.EASE_IN)
        label.removeFromParent()
    }

    private fun counterText(centerX: Double): Text =
        text("", textSize = COUNTER_TEXT_SIZE, font = assets.smallFont, alignment = TextAlignment.TOP_CENTER)
            .position(centerX, COUNTER_Y)

    private fun settingsImage(bitmap: Bitmap): Image =
        image(bitmap, anchorX = 1.0, anchorY = 0.0)
            .scale(SETTINGS_SIZE / bitmap.width)
            .position(ScreenLayout.VIRTUAL_WIDTH - SETTINGS_MARGIN, SETTINGS_MARGIN)

    private companion object {
        const val ICON_SIZE = 64.0
        const val ICON_Y = 108.0
        const val COUNTER_Y = 140.0
        const val COUNTER_TEXT_SIZE = 56.0
        const val MOVES_X = 152.0
        const val FIRST_OBJECTIVE_X = 260.0
        const val OBJECTIVE_SPACING = 100.0
        const val SCORE_TEXT_SIZE = 72.0
        const val SCORE_RIGHT_X = 690.0
        const val SCORE_Y = 70.0
        const val MULTIPLIER_TEXT_SIZE = 96.0
        const val MULTIPLIER_Y = 150.0
        const val SETTINGS_SIZE = 84.0
        const val SETTINGS_MARGIN = 16.0
    }
}
