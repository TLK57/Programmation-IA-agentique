package j4k.candycrush.ui

import com.soywiz.korge.view.Container
import com.soywiz.korge.view.addTo
import j4k.candycrush.GameSession
import j4k.candycrush.GameStatus
import j4k.candycrush.TurnOutcome
import j4k.candycrush.TurnResult
import j4k.candycrush.Wave
import j4k.candycrush.math.PositionGrid.Position
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

/**
 * Déroulement de la partie à l'écran : transmet les gestes à la logique ([GameSession]),
 * joue les animations et les sons de chaque vague, puis affiche l'écran de fin.
 * Les gestes sont ignorés tant qu'une animation est en cours ou que l'écran de fin est affiché.
 *
 * @param overlayParent conteneur dans lequel l'écran de fin est affiché, par-dessus la grille.
 */
class GameController(
    private val session: GameSession,
    private val board: BoardView,
    private val hud: HudView,
    private val sounds: SoundEffects,
    private val assets: GameAssets,
    private val overlayParent: Container,
    private val scope: CoroutineScope,
) {
    private var animation: Job? = null
    private var endScreen: EndScreen? = null

    private val isLocked: Boolean get() = animation?.isActive == true || endScreen != null

    /** Affiche la grille et branche les gestes du joueur. */
    fun start() {
        refresh()
        SwipeInput(board, isLocked = { isLocked }, onSwipe = ::onSwipe).attach()
    }

    /** Rejouer / Recommencer (EF-31) : arrête les animations, recharge le niveau d'origine et ferme l'écran de fin. */
    fun restart() = resetWith { session.restart() }

    /** Nouvelle grille / Mélanger (EF-32) : arrête les animations, mélange la grille et ferme l'écran de fin. */
    fun newGrid() = resetWith { session.shuffle() }

    /** Bascule entre les bonbons et les lettres A à E (touche de débogage `D`). */
    fun toggleLetters() {
        board.showLetters = !board.showLetters
        if (!isLocked) board.showField(session.field)
    }

    private fun resetWith(action: () -> Unit) {
        val running = animation
        scope.launch {
            running?.cancelAndJoin()
            action()
            closeEndScreen()
            refresh()
        }
    }

    private fun onSwipe(from: Position, to: Position) {
        if (isLocked) return
        val result = session.play(from, to)
        if (result.outcome == TurnOutcome.Ignored) return

        animation = scope.launch {
            try {
                animate(from, to, result)
            } finally {
                refresh()
            }
            if (session.status != GameStatus.Playing) showEndScreen(session.status == GameStatus.Won)
        }
    }

    private suspend fun animate(from: Position, to: Position, result: TurnResult) {
        when (result.outcome) {
            TurnOutcome.Rejected -> {
                sounds.playWrongMove()
                board.animateRejectedSwap(from, to)
            }
            TurnOutcome.Played -> {
                var score = session.score - result.waves.sumOf { it.points }
                hud.update(session)
                hud.showScore(score)
                board.animateSwap(from, to)
                result.waves.forEach { wave ->
                    score += wave.points
                    animateWave(wave, score)
                }
            }
            TurnOutcome.Ignored -> Unit
        }
    }

    /** Une vague : son, suppression, points et multiplicateur, puis chute et remplissage. */
    private suspend fun animateWave(wave: Wave, scoreAfterWave: Int) {
        sounds.playClear()
        sounds.playCombo(wave.multiplier)
        if (wave.multiplier > 1) scope.launch { hud.showMultiplier(wave.multiplier) }

        board.animateRemoval(wave.removed)
        hud.showScore(scoreAfterWave)
        val middle = wave.removed[wave.removed.size / 2].position
        scope.launch { board.showPoints(wave.points, middle) }

        board.animateFall(wave.drops, wave.inserts)
    }

    private fun showEndScreen(won: Boolean) {
        closeEndScreen()
        endScreen = EndScreen(assets, won, onReplay = ::restart, onNewGrid = ::newGrid).addTo(overlayParent)
    }

    private fun closeEndScreen() {
        endScreen?.removeFromParent()
        endScreen = null
    }

    private fun refresh() {
        board.showField(session.field)
        hud.update(session)
    }
}
