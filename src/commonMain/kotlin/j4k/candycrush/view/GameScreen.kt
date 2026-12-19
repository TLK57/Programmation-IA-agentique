package j4k.candycrush.view

import com.soywiz.korev.Key
import com.soywiz.korge.input.keys
import com.soywiz.korge.input.mouse
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onUpAnywhere
import com.soywiz.korge.view.Stage
import com.soywiz.korge.view.image
import j4k.candycrush.audio.AudioManager
import j4k.candycrush.game.GameSession
import j4k.candycrush.game.GameStatus
import j4k.candycrush.game.TurnResult
import j4k.candycrush.game.Wave
import j4k.candycrush.input.Swipe
import j4k.candycrush.input.SwipeDetector
import j4k.candycrush.model.Tile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * L'écran unique du jeu : relie la logique ([GameSession]) à l'affichage (grille, haut de l'écran, menu,
 * écran de fin), à l'audio et aux gestes du joueur. Chaque coup est calculé d'un bloc par la logique,
 * puis rejoué à l'écran vague après vague ; les gestes sont ignorés tant que l'animation n'est pas finie.
 */
class GameScreen(
    private val stage: Stage,
    private val assets: Assets,
    private val audio: AudioManager,
    private val scope: CoroutineScope,
) {
    private val session = GameSession()
    private var grid = gridForCurrentLevel()
    private var swipeDetector = SwipeDetector(grid)
    private val board: BoardView
    private val hud: HudView
    private val dialog: EndDialog
    private var turnJob: Job? = null

    init {
        stage.image(assets.background)
        board = BoardView(stage, assets, grid)
        hud = HudView(stage, assets, session.objectives)
        SettingsMenu(stage, assets, audio, onShuffle = ::shuffle, onRestart = ::restart)
        dialog = EndDialog(stage, assets, onReplay = ::restart, onNewGrid = ::shuffle, onNext = ::nextLevel)
        refreshAll()
        installPointerInput()
        installDebugKeys()
    }

    private val isAnimating: Boolean get() = turnJob?.isActive == true

    private fun acceptsGestures(): Boolean = !isAnimating && !dialog.isShown

    private fun installPointerInput() {
        stage.onDown {
            if (acceptsGestures()) swipeDetector.press(it.currentPosStage.x, it.currentPosStage.y)
        }
        stage.mouse {
            onMoveAnywhere {
                if (swipeDetector.isTracking) swipeDetector.drag(it.currentPosStage.x, it.currentPosStage.y)?.let(::requestSwap)
            }
        }
        stage.onUpAnywhere {
            if (swipeDetector.isTracking) swipeDetector.release(it.currentPosStage.x, it.currentPosStage.y)?.let(::requestSwap)
        }
    }

    private fun installDebugKeys() {
        stage.keys {
            down(Key.P) { println(session.field) }
            down(Key.D) { toggleDebugSheet() }
            down(Key.S) { shuffle() }
            down(Key.R) { restart() }
        }
    }

    private fun requestSwap(swipe: Swipe) {
        if (!acceptsGestures()) return
        turnJob = scope.launch { playTurn(swipe) }
    }

    private suspend fun playTurn(swipe: Swipe) {
        val scoreBefore = session.score
        val collectedBefore = session.objectives.associate { it.tile to session.collectedCount(it.tile) }
        val result = session.playMove(swipe.from, swipe.to)
        if (!result.accepted) {
            audio.playWrongMove()
            board.animateRejectedSwap(swipe.from, swipe.to)
            return
        }
        hud.setMoves(session.movesLeft)
        board.animateSwap(swipe.from, swipe.to)
        playWaves(result, scoreBefore, collectedBefore.toMutableMap())
        if (result.status != GameStatus.PLAYING) {
            dialog.show(won = result.status == GameStatus.WON, canGoNext = session.canGoToNextLevel)
        }
    }

    private suspend fun playWaves(result: TurnResult, scoreBefore: Int, collected: MutableMap<Tile, Int>) {
        var score = scoreBefore
        for (wave in result.waves) {
            audio.playClear()
            audio.playCombo(wave.multiplier)
            board.animateRemoval(wave.removed)
            score += wave.points
            wave.removed.forEach { collected[it.tile] = (collected[it.tile] ?: 0) + 1 }
            showWaveFeedback(wave, score, collected)
            board.animateFall(wave.drops, wave.inserts)
            audio.playDrop()
        }
    }

    private fun showWaveFeedback(wave: Wave, score: Int, collected: Map<Tile, Int>) {
        hud.setScore(score)
        session.objectives.forEach { hud.setRemaining(it.tile, it.goal - (collected[it.tile] ?: 0)) }
        val middle = wave.removed[wave.removed.size / 2].position
        scope.launch { board.showPoints(wave.points, middle) }
        if (wave.multiplier > 1) scope.launch { hud.flashMultiplier(wave.multiplier) }
    }

    /** Rejouer / Recommencer (EF-31) : arrête les animations et recharge le niveau en cours tel qu'à l'origine. */
    private fun restart() {
        stopTurn()
        session.restart()
        refreshAll()
    }

    /** Nouvelle grille / Mélanger (EF-32) : arrête les animations et tire une grille sans alignement. */
    private fun shuffle() {
        stopTurn()
        session.shuffle()
        refreshAll()
    }

    /** Suivant : arrête les animations, charge le niveau suivant et adapte la grille et les objectifs affichés. */
    private fun nextLevel() {
        stopTurn()
        if (!session.nextLevel()) return
        grid = gridForCurrentLevel()
        swipeDetector = SwipeDetector(grid)
        board.grid = grid
        hud.setObjectives(session.objectives)
        refreshAll()
    }

    /** Grille de pixels adaptée au nombre de colonnes et de lignes du niveau en cours. */
    private fun gridForCurrentLevel() = Layout.positionGrid(session.field.columnsSize, session.field.rowSize)

    private fun stopTurn() {
        turnJob?.cancel()
        turnJob = null
        swipeDetector.cancel()
    }

    private fun toggleDebugSheet() {
        if (isAnimating) return
        board.debugSheet = !board.debugSheet
        board.rebuild(session.field)
    }

    private fun refreshAll() {
        dialog.hide()
        board.rebuild(session.field)
        hud.hideMultiplier()
        hud.setScore(session.score)
        hud.setMoves(session.movesLeft)
        session.objectives.forEach { hud.setRemaining(it.tile, session.remaining(it)) }
    }
}
