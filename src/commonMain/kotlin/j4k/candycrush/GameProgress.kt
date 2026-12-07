package j4k.candycrush

import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile

/** Holds deterministic score, collection, move and end-state rules. */
class GameProgress(private val goals: List<Level.TileObjective>, initialMoves: Int = 42) {
    var score: Int = 0; private set
    var movesLeft: Int = initialMoves; private set
    private val collected = mutableMapOf<Tile, Int>()
    val remainingGoals: Map<Tile, Int> get() = goals.associate { it.tile to (it.goal - (collected[it.tile] ?: 0)).coerceAtLeast(0) }
    /** Applies a cleared wave; the first multiplier is supplied by the caller. */
    fun clearWave(counts: Map<Tile, Int>, multiplier: Int): Int {
        val removed = counts.values.sum()
        counts.forEach { (tile, count) -> collected[tile] = (collected[tile] ?: 0) + count }
        val points = removed * POINTS_PER_CANDY * multiplier
        score += points
        return points
    }
    /** Records one accepted move. */
    fun spendMove() { movesLeft = (movesLeft - 1).coerceAtLeast(0) }
    /** Evaluates the stable board outcome. */
    fun outcome(): Outcome = if (goals.all { (collected[it.tile] ?: 0) >= it.goal }) Outcome.Victory else if (movesLeft == 0) Outcome.Defeat else Outcome.Playing
    /** Clears all counters for a fresh game. */
    fun reset(initialMoves: Int = 42) { score = 0; movesLeft = initialMoves; collected.clear() }
    enum class Outcome { Playing, Victory, Defeat }
    companion object { const val POINTS_PER_CANDY = 20 }
}
