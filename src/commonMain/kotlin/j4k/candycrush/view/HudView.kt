package j4k.candycrush.view

import com.soywiz.klock.TimeSpan
import com.soywiz.klock.seconds
import com.soywiz.korge.tween.get
import com.soywiz.korge.tween.tween
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.addTo
import com.soywiz.korge.view.anchor
import com.soywiz.korge.view.container
import com.soywiz.korge.view.position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile

/** Taille du texte des compteurs (coups, objectifs). */
private const val COUNTER_TEXT_SIZE = 56.0

/** Taille du texte du score. */
private const val SCORE_TEXT_SIZE = 80.0

/** Taille du texte du multiplicateur (« x2 »…). */
private const val MULTIPLIER_TEXT_SIZE = 96.0

/** Durée d'effacement du multiplicateur (EF-21). */
private val MULTIPLIER_FADE_TIME: TimeSpan = 1.5.seconds

/** Centre horizontal du premier compteur (coups). */
private const val FIRST_COUNTER_X = 140.0

/** Écart horizontal entre deux compteurs. */
private const val COUNTER_SPACING = 100.0

/** Taille d'affichage des icônes des compteurs. */
private const val COUNTER_ICON_SIZE = 64.0

/** Haut des nombres des compteurs, sous leur icône. */
private const val COUNTER_TEXT_TOP = 108.0

/** Centre vertical du score. */
private const val SCORE_CENTER_Y = 75.0

/** Centre vertical du multiplicateur, sous le score. */
private const val MULTIPLIER_CENTER_Y = 175.0

/** Centre horizontal du multiplicateur. */
private const val MULTIPLIER_CENTER_X = 560.0

/**
 * Le haut de l'écran : coups restants, objectifs restants, score et multiplicateur.
 * Les valeurs affichées sont fournies par le contrôleur, vague après vague.
 */
class HudView(parent: Container, private val assets: Assets, objectives: List<Level.TileObjective>) {

    private val root: Container = parent.container()
    private val movesText: Label = counter(root, 0, Image(assets.movesIcon))
    private val objectivesLayer: Container = root.container()
    private var objectiveTexts: Map<Tile, Label> = emptyMap()

    init {
        setObjectives(objectives)
    }

    /** Remplace les compteurs d'objectifs par ceux de [objectives] (changement de niveau). */
    fun setObjectives(objectives: List<Level.TileObjective>) {
        objectivesLayer.removeChildren()
        objectiveTexts = objectives.withIndex().associate { (index, objective) ->
            objective.tile to counter(objectivesLayer, index + 1, Image(assets.candies.getValue(objective.tile)))
        }
    }
    private val scoreText = Label(root, assets.bigFont, SCORE_TEXT_SIZE, Layout.SCORE_RIGHT, SCORE_CENTER_Y, ALIGN_END, ALIGN_CENTER, "0")
    private val multiplierText = Label(root, assets.bigFont, MULTIPLIER_TEXT_SIZE, MULTIPLIER_CENTER_X, MULTIPLIER_CENTER_Y, ALIGN_CENTER, ALIGN_CENTER)
        .also { it.view.alpha = 0.0 }

    /** Affiche le nombre de coups restants. */
    fun setMoves(moves: Int) {
        movesText.value = moves.coerceAtLeast(0).toString()
    }

    /** Affiche le nombre de bonbons [tile] restant à collecter. */
    fun setRemaining(tile: Tile, remaining: Int) {
        objectiveTexts[tile]?.value = remaining.coerceAtLeast(0).toString()
    }

    /** Affiche le score total. */
    fun setScore(score: Int) {
        scoreText.value = score.toString()
    }

    /** Affiche « x[multiplier] » en grand sous le score puis l'efface (EF-21). */
    suspend fun flashMultiplier(multiplier: Int) {
        val view = multiplierText.view
        multiplierText.value = "x$multiplier"
        view.alpha = 1.0
        view.tween(view::alpha[0.0], time = MULTIPLIER_FADE_TIME)
    }

    /** Cache immédiatement le multiplicateur. */
    fun hideMultiplier() {
        multiplierText.view.alpha = 0.0
    }

    private fun counter(layer: Container, slot: Int, icon: Image): Label {
        val x = FIRST_COUNTER_X + slot * COUNTER_SPACING
        icon.addTo(layer)
        icon.anchor(0.5, 0.5)
        icon.scale = COUNTER_ICON_SIZE / maxOf(icon.width, icon.height)
        icon.position(x, Layout.HUD_TOP)
        return Label(layer, assets.smallFont, COUNTER_TEXT_SIZE, x, COUNTER_TEXT_TOP, ALIGN_CENTER)
    }
}
