package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/** Gère le score, les objectifs, les réactions en chaîne et la fin d'un niveau. */
class GameSession(
    val level: Level,
    private val tileStore: ((Int) -> Tile)? = null
) {
    private val mechanics = GameMechanics(level.field)
    private val collected = mutableMapOf<Tile, Int>()

    /** Score total accumulé pendant la partie. */
    var score: Int = 0
        private set

    /** Nombre de coups qui restent. */
    var movesRemaining: Int = level.maxMoves
        private set

    /** État actuel de la partie. */
    var outcome: Outcome = Outcome.InProgress
        private set

    /** Nombre restant pour chaque objectif du niveau. */
    val objectives: List<ObjectiveProgress>
        get() = level.tileObjectives.map { objective ->
            val amountCollected = collected[objective.tile] ?: 0
            ObjectiveProgress(
                objective.tile,
                objective.goal,
                amountCollected,
                (objective.goal - amountCollected).coerceAtLeast(0)
            )
        }

    /** Joue un échange valide et renvoie le détail de ses vagues, ou une liste vide si refusé. */
    fun playSwap(a: Position, b: Position): List<WaveResult> {
        if (outcome != Outcome.InProgress || movesRemaining == 0 || !mechanics.isSwapAllowed(a, b)) {
            return emptyList()
        }

        mechanics.swapTiles(a, b)
        movesRemaining--

        var matches = findMatchesThrough(listOf(a, b))
        var multiplier = if (matches.size > 1) 2 else 1
        val waves = mutableListOf<WaveResult>()

        while (matches.isNotEmpty()) {
            val cellsToClear = matches.flatMap { it.positions }.distinct()
            val removedTiles = cellsToClear.map { level.field.getTileCell(it) }
            removedTiles.forEach { cell ->
                mechanics.removeTile(cell.position)
                collected[cell.tile] = (collected[cell.tile] ?: 0) + 1
            }

            val points = removedTiles.size * POINTS_PER_TILE * multiplier
            score += points
            val dropMoves = mechanics.dropAllToGround()
            val insertMoves = mechanics.getNewTileMoves { column ->
                tileStore?.invoke(column) ?: level.getNextTile(column)
            }
            mechanics.insert(insertMoves)
            waves.add(
                WaveResult(
                    removedTiles = removedTiles,
                    multiplier = multiplier,
                    points = points,
                    dropMoves = dropMoves,
                    insertMoves = insertMoves,
                    scoreTotal = score,
                    objectives = objectives
                )
            )

            matches = findAllMatches()
            if (matches.isNotEmpty()) multiplier++
        }

        outcome = when {
            objectives.all { it.remaining == 0 } -> Outcome.Victory
            movesRemaining == 0 -> Outcome.Defeat
            else -> Outcome.InProgress
        }
        return waves
    }

    /** Recharge la grille d'origine et réinitialise tous les compteurs. */
    fun replay() {
        level.restoreInitialState()
        resetCounters()
    }

    /** Mélange la grille sans créer d'alignement et réinitialise les compteurs. */
    fun newGrid(tileStore: () -> Tile = { Tile.randomTile() }) {
        level.restoreInitialState()
        for (row in 0 until level.field.rowSize) {
            for (column in 0 until level.field.columnsSize) {
                var tile: Tile
                do {
                    tile = tileStore()
                } while (!tile.isTile() || createsMatchAt(column, row, tile))
                level.field[column, row] = tile
            }
        }
        resetCounters()
    }

    private fun createsMatchAt(column: Int, row: Int, tile: Tile): Boolean {
        val createsHorizontal = column >= 2 &&
            level.field[column - 1, row] == tile &&
            level.field[column - 2, row] == tile
        val createsVertical = row >= 2 &&
            level.field[column, row - 1] == tile &&
            level.field[column, row - 2] == tile
        return createsHorizontal || createsVertical
    }

    private fun resetCounters() {
        collected.clear()
        score = 0
        movesRemaining = level.maxMoves
        outcome = Outcome.InProgress
    }

    private fun findMatchesThrough(positions: List<Position>): List<MatchLine> {
        val lines = linkedSetOf<MatchLine>()
        positions.forEach { position ->
            addMatchesAt(position, lines)
        }
        return lines.toList()
    }

    private fun findAllMatches(): List<MatchLine> {
        val lines = linkedSetOf<MatchLine>()
        for (row in 0 until level.field.rowSize) {
            for (column in 0 until level.field.columnsSize) {
                addMatchesAt(Position(column, row), lines)
            }
        }
        return lines.toList()
    }

    private fun addMatchesAt(position: Position, matches: MutableSet<MatchLine>) {
        val horizontal = mechanics.getHorizontalSurroundings(position)
        if (horizontal.size >= MIN_MATCH_SIZE) {
            matches.add(MatchLine(horizontal = true, positions = horizontal.map { it.position }))
        }
        val vertical = mechanics.getVerticalSurroundings(position)
        if (vertical.size >= MIN_MATCH_SIZE) {
            matches.add(MatchLine(horizontal = false, positions = vertical.map { it.position }))
        }
    }

    /** Résultat de la partie après stabilisation d'un coup. */
    enum class Outcome {
        InProgress,
        Victory,
        Defeat
    }

    /** Progression d'un objectif de collecte. */
    data class ObjectiveProgress(
        val tile: Tile,
        val goal: Int,
        val collected: Int,
        val remaining: Int
    )

    /** Résultat du score d'une vague, avec les bonbons supprimés. */
    data class WaveResult(
        val removedTiles: List<TileCell>,
        val multiplier: Int,
        val points: Int,
        val dropMoves: List<GameMechanics.Move> = emptyList(),
        val insertMoves: List<GameMechanics.InsertMove> = emptyList(),
        val scoreTotal: Int = 0,
        val objectives: List<ObjectiveProgress> = emptyList()
    )

    private data class MatchLine(val horizontal: Boolean, val positions: List<Position>)

    private companion object {
        const val MIN_MATCH_SIZE = 3
        const val POINTS_PER_TILE = 20
    }
}
