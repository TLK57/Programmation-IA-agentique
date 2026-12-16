package j4k.candycrush.ui

import j4k.candycrush.GameSession
import j4k.candycrush.TurnOutcome
import j4k.candycrush.TurnResult
import j4k.candycrush.Wave
import j4k.candycrush.math.PositionGrid.Position
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Déroulement de la partie à l'écran : transmet les gestes à la logique ([GameSession]),
 * puis joue les animations et les sons de chaque vague. Les gestes sont ignorés tant qu'une animation est en cours.
 */
class GameController(
    private val session: GameSession,
    private val board: BoardView,
    private val hud: HudView,
    private val sounds: SoundEffects,
    private val scope: CoroutineScope,
) {
    /** Vrai pendant qu'un coup est animé (EF-06, EF-16). */
    var isAnimating: Boolean = false
        private set

    /** Branche les gestes du joueur sur la grille. */
    fun start() {
        board.showField(session.field)
        hud.update(session)
        SwipeInput(board, isLocked = { isAnimating }, onSwipe = ::onSwipe).attach()
    }

    private fun onSwipe(from: Position, to: Position) {
        if (isAnimating) return
        val result = session.play(from, to)
        if (result.outcome == TurnOutcome.Ignored) return

        isAnimating = true
        scope.launch {
            try {
                animate(from, to, result)
            } finally {
                board.showField(session.field)
                hud.update(session)
                isAnimating = false
            }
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
}
