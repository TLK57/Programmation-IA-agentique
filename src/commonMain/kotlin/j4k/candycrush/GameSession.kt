package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile

/** Résultat terminal d'une partie, ou état d'une partie encore active. */
enum class GameState { PLAYING, WON, LOST }

/** Résumé d'une vague de suppression et de ses points. */
data class WaveResult(
    val removed: List<Position>,
    val points: Int,
    val multiplier: Int,
    val dropMoves: List<Move>,
    val insertions: List<InsertMove>,
    val scoreAfterWave: Int,
    val remainingObjectives: Map<Tile, Int>
)

/** Résultat d'un échange et de toutes les vagues qu'il déclenche. */
data class TurnResult(
    val accepted: Boolean,
    val waves: List<WaveResult>,
    val state: GameState,
    val remainingMoves: Int,
    val score: Int
)

/** Logique complète d'une partie, indépendante du rendu et des entrées. */
class GameSession(
    val level: Level,
    private val tileStore: ((Int) -> Tile)? = null,
    private val randomTile: () -> Tile = { Tile.randomTile() }
) {
    private val mechanics = GameMechanics(level.field)
    private val collected = level.objectives.associate { it.tile to 0 }.toMutableMap()

    /** Nombre de coups encore disponibles. */
    var remainingMoves: Int = level.initialMoves
        private set

    private var multiplier = 1

    /** Score total de la partie. */
    var score: Int = 0
        private set

    /** État actuel de la partie. */
    var state: GameState = GameState.PLAYING
        private set

    /** Nombre de bonbons encore demandés pour l'objectif correspondant. */
    fun remainingFor(tile: Tile): Int {
        val goal = level.objectives.firstOrNull { it.tile == tile }?.goal ?: return 0
        return (goal - (collected[tile] ?: 0)).coerceAtLeast(0)
    }

    /** Tente un échange et résout les suppressions, réactions en chaîne et fin de partie. */
    fun playSwap(a: Position, b: Position): TurnResult {
        if (state != GameState.PLAYING || !mechanics.isSwapAllowed(a, b)) return result(false, emptyList())
        mechanics.swapTiles(a, b)
        val firstWaveGroups = matchGroupsThrough(a) + matchGroupsThrough(b)
        val initialMultiplier = if (firstWaveGroups.distinct().size > 1) 2 else 1
        remainingMoves = (remainingMoves - 1).coerceAtLeast(0)
        val waves = mutableListOf<WaveResult>()
        multiplier = maxOf(multiplier, initialMultiplier)
        var matches = cellsIn(firstWaveGroups)
        while (matches.isNotEmpty()) {
            val removed = matches.toList()
            removed.forEach { position ->
                val tile = level.field[position]
                if (tile.isTile()) collected[tile] = (collected[tile] ?: 0) + 1
                mechanics.removeTile(position)
            }
            val points = removed.size * POINTS_PER_TILE * multiplier
            score += points
            val dropMoves = mechanics.dropAllToGround()
            val insertions = mechanics.getNewTileMoves { column -> tileStore?.invoke(column) ?: level.getNextTile(column) }
            mechanics.insert(insertions)
            waves += WaveResult(
                removed = removed,
                points = points,
                multiplier = multiplier,
                dropMoves = dropMoves,
                insertions = insertions,
                scoreAfterWave = score,
                remainingObjectives = level.objectives.associate { it.tile to remainingFor(it.tile) }
            )
            matches = mechanics.listMatchLines().flatten().toSet()
            if (matches.isNotEmpty()) multiplier++
        }
        updateGameState()
        return result(true, waves)
    }

    /** Recommence le niveau avec sa grille et sa réserve d'origine. */
    fun restart() {
        level.reset()
        remainingMoves = level.initialMoves
        score = 0
        collected.keys.toList().forEach { collected[it] = 0 }
        state = GameState.PLAYING
        multiplier = 1
    }

    /** Remplace la grille par une grille aléatoire sans alignements et réinitialise les objectifs. */
    fun shuffle() {
        for (row in 0 until level.field.rowSize) {
            for (column in 0 until level.field.columnsSize) {
                val position = Position(column, row)
                var candidate = randomTile()
                var attempts = 0
                while (wouldMakeMatch(position, candidate) && attempts < MAX_SHUFFLE_RETRIES) {
                    candidate = randomTile()
                    attempts++
                }
                if (wouldMakeMatch(position, candidate)) {
                    candidate = Tile.values().first { it.isTile() && !wouldMakeMatch(position, it) }
                }
                level.field[position] = candidate
            }
        }
        remainingMoves = level.initialMoves
        score = 0
        collected.keys.toList().forEach { collected[it] = 0 }
        state = GameState.PLAYING
        multiplier = 1
    }

    private fun wouldMakeMatch(position: Position, tile: Tile): Boolean {
        val oldTile = level.field[position]
        level.field[position] = tile
        val matched = mechanics.isInRowWithThree(position)
        level.field[position] = oldTile
        return matched
    }

    private fun matchGroupsThrough(position: Position): List<List<Position>> {
        if (!level.field[position].isTile()) return emptyList()
        val horizontal = mechanics.getHorizontalSurroundings(position)
            .takeIf { it.size >= GameMechanics.MIN_MATCH_SIZE }
            ?.map { it.position }
        val vertical = mechanics.getVerticalSurroundings(position)
            .takeIf { it.size >= GameMechanics.MIN_MATCH_SIZE }
            ?.map { it.position }
        return listOfNotNull(vertical, horizontal)
    }

    private fun cellsIn(groups: List<List<Position>>): Set<Position> = groups.flatten().toSet()

    private fun updateGameState() {
        state = when {
            level.objectives.all { remainingFor(it.tile) == 0 } -> GameState.WON
            remainingMoves == 0 -> GameState.LOST
            else -> GameState.PLAYING
        }
    }

    private fun result(accepted: Boolean, waves: List<WaveResult>) =
        TurnResult(accepted, waves, state, remainingMoves, score)

    companion object {
        /** Points attribués à chaque bonbon supprimé avant multiplicateur. */
        const val POINTS_PER_TILE = 20

        private const val MAX_SHUFFLE_RETRIES = 100
    }
}
