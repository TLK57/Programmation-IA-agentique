package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Level.TileObjective
import j4k.candycrush.model.Tile
import j4k.candycrush.model.Tile.A
import j4k.candycrush.model.Tile.B
import j4k.candycrush.model.Tile.C
import j4k.candycrush.model.Tile.D
import j4k.candycrush.model.Tile.E
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GameSessionTest {

    /**
     * Grille où échanger (1,1) et (1,2) aligne trois A sur la ligne du milieu.
     * Après la suppression et la chute, seule la ligne du haut est à remplir (colonnes 0, 1, 2).
     */
    private val simpleGrid = """
        [B, C, D]
        [A, E, A]
        [C, A, B]
    """
    private val simpleSwap = Position(1, 1) to Position(1, 2)

    /** Bonbons de remplissage qui ne forment aucun nouvel alignement après le coup [simpleSwap]. */
    private val calmRefill = arrayOf(E, D, A)

    private fun session(
        grid: String,
        vararg refill: Tile,
        maxMoves: Int = 10,
        objectives: List<TileObjective> = listOf(TileObjective(A, 100)),
    ): GameSession {
        val remaining = refill.toMutableList()
        val level = Level(grid, null, maxMoves, objectives, randomTileSource = { remaining.removeAt(0) })
        return GameSession(level)
    }

    private fun GameSession.play(swap: Pair<Position, Position>) = play(swap.first, swap.second)

    // --- Coup refusé ou ignoré ---

    @Test
    fun rejectedSwapChangesNothing() {
        val game = session(simpleGrid)
        val result = game.play(Position(0, 0), Position(1, 0))
        assertEquals(TurnOutcome.Rejected, result.outcome)
        assertTrue(result.waves.isEmpty())
        assertEquals(10, game.movesLeft)
        assertEquals(0, game.score)
        assertEquals(Level(simpleGrid).field.toString(), game.field.toString())
    }

    @Test
    fun swapWithHoleIsRejected() {
        val game = session("[A, A, H]\n[C, D, A]")
        assertEquals(TurnOutcome.Rejected, game.play(Position(2, 0), Position(2, 1)).outcome)
    }

    @Test
    fun diagonalSwapIsIgnored() {
        val game = session(simpleGrid)
        assertEquals(TurnOutcome.Ignored, game.play(Position(0, 0), Position(1, 1)).outcome)
        assertEquals(10, game.movesLeft)
    }

    @Test
    fun distantOrOutsideSwapIsIgnored() {
        val game = session(simpleGrid)
        assertEquals(TurnOutcome.Ignored, game.play(Position(0, 0), Position(2, 0)).outcome)
        assertEquals(TurnOutcome.Ignored, game.play(Position(2, 0), Position(3, 0)).outcome)
        assertEquals(TurnOutcome.Ignored, game.play(Position(0, 0), Position(0, -1)).outcome)
        assertEquals(10, game.movesLeft)
    }

    // --- Points d'une vague ---

    @Test
    fun wavePointsFormula() {
        assertEquals(60, GameSession.wavePoints(removedCount = 3, multiplier = 1))
        assertEquals(200, GameSession.wavePoints(removedCount = 5, multiplier = 2))
        assertEquals(240, GameSession.wavePoints(removedCount = 4, multiplier = 3))
    }

    @Test
    fun singleAlignmentGivesOneWaveAtMultiplierOne() {
        val game = session(simpleGrid, *calmRefill)
        val result = game.play(simpleSwap)

        assertEquals(TurnOutcome.Played, result.outcome)
        assertEquals(1, result.waves.size)
        val wave = result.waves.single()
        assertEquals(1, wave.multiplier)
        assertEquals(60, wave.points)
        assertEquals(listOf(Position(0, 1), Position(1, 1), Position(2, 1)), wave.removed.map { it.position })
        assertTrue(wave.removed.all { it.tile == A })
        assertEquals(60, game.score)
        assertEquals(9, game.movesLeft)
        assertEquals("[E, D, A]\n[B, C, D]\n[C, E, B]", game.field.toString())
    }

    @Test
    fun waveRecordsDropsAndInserts() {
        val game = session(simpleGrid, *calmRefill)
        val wave = game.play(simpleSwap).waves.single()
        assertEquals(
            listOf(
                Move(target = Position(0, 1), tile = Position(0, 0)),
                Move(target = Position(1, 1), tile = Position(1, 0)),
                Move(target = Position(2, 1), tile = Position(2, 0)),
            ),
            wave.drops,
        )
        assertEquals(
            listOf(InsertMove(Position(0, 0), E), InsertMove(Position(1, 0), D), InsertMove(Position(2, 0), A)),
            wave.inserts,
        )
    }

    // --- Multiplicateur ---

    @Test
    fun twoAlignmentsAtOnceGiveMultiplierTwoAndCountCrossingTileOnce() {
        // Échanger (1,1) B et (1,0) A forme la ligne A A A et la colonne A A A (lignes 1 à 3) : 5 bonbons, ×2.
        val grid = """
            [C, A, D]
            [A, B, A]
            [D, A, C]
            [B, A, E]
        """
        val game = session(grid, A, E, E, B, A)
        val result = game.play(Position(1, 1), Position(1, 0))

        val wave = result.waves.single()
        assertEquals(2, wave.multiplier)
        assertEquals(5, wave.removed.size)
        assertEquals(200, wave.points)
        assertEquals(200, game.score)
        assertEquals(5, game.collectedCount(A))
        assertEquals("[E, B, A]\n[C, E, D]\n[D, A, C]\n[B, B, E]", game.field.toString())
    }

    @Test
    fun chainReactionAddsOneToMultiplierAtEachWave() {
        // Vague 1 : la ligne A A A (×1). Le remplissage E E E forme un alignement (vague 2, ×2),
        // puis encore E E E (vague 3, ×3), puis un remplissage calme.
        val game = session(simpleGrid, E, E, E, E, E, E, *calmRefill)
        val result = game.play(simpleSwap)

        assertEquals(listOf(1, 2, 3), result.waves.map { it.multiplier })
        assertEquals(listOf(60, 120, 180), result.waves.map { it.points })
        assertEquals(360, game.score)
        assertEquals(9, game.movesLeft)
        assertEquals(3, game.collectedCount(A))
        assertEquals(6, game.collectedCount(E))
    }

    @Test
    fun multiplierStartsAgainAtEachMove() {
        // Coup 1 : vague ×1 puis réaction en chaîne ×2. Le remplissage C D E permet ensuite
        // d'échanger (0,1) B et (1,1) C pour aligner C C C dans la colonne 0 : vague ×1.
        val game = session(simpleGrid, E, E, E, C, D, E, A, D, B)
        val first = game.play(simpleSwap)
        assertEquals(listOf(1, 2), first.waves.map { it.multiplier })

        val second = game.play(Position(0, 1), Position(1, 1))
        assertEquals(TurnOutcome.Played, second.outcome)
        assertEquals(listOf(1), second.waves.map { it.multiplier })
        assertEquals(60 + 120 + 60, game.score)
        assertEquals(8, game.movesLeft)
    }

    // --- Objectifs ---

    @Test
    fun remainingObjectiveCountsChainReactions() {
        val objective = TileObjective(E, 10)
        val game = session(simpleGrid, E, E, E, *calmRefill, objectives = listOf(objective))
        game.play(simpleSwap)
        assertEquals(7, game.remaining(objective))
    }

    @Test
    fun remainingObjectiveNeverBelowZero() {
        val objective = TileObjective(A, 1)
        val game = session(simpleGrid, *calmRefill, objectives = listOf(objective, TileObjective(B, 50)))
        game.play(simpleSwap)
        assertEquals(3, game.collectedCount(A))
        assertEquals(0, game.remaining(objective))
    }

    @Test
    fun initialStateOfDefaultLevel() {
        val game = GameSession(Level.createDefault())
        assertEquals(0, game.score)
        assertEquals(42, game.movesLeft)
        assertEquals(GameStatus.Playing, game.status)
        assertEquals(listOf(18, 22), game.level.objectives.map { game.remaining(it) })
    }

    // --- Fin du niveau ---

    @Test
    fun gameContinuesWhileMovesLeftAndObjectivesNotReached() {
        val game = session(simpleGrid, *calmRefill, maxMoves = 2)
        game.play(simpleSwap)
        assertEquals(GameStatus.Playing, game.status)
    }

    @Test
    fun victoryWhenAllObjectivesReached() {
        val game = session(simpleGrid, *calmRefill, maxMoves = 5, objectives = listOf(TileObjective(A, 3)))
        game.play(simpleSwap)
        assertEquals(GameStatus.Won, game.status)
        assertEquals(4, game.movesLeft)
    }

    @Test
    fun noVictoryWhileOneObjectiveIsMissing() {
        val objectives = listOf(TileObjective(A, 3), TileObjective(C, 1))
        val game = session(simpleGrid, *calmRefill, maxMoves = 5, objectives = objectives)
        game.play(simpleSwap)
        assertEquals(GameStatus.Playing, game.status)
    }

    @Test
    fun defeatWhenNoMovesLeftAndObjectiveNotReached() {
        val game = session(simpleGrid, *calmRefill, maxMoves = 1, objectives = listOf(TileObjective(A, 10)))
        game.play(simpleSwap)
        assertEquals(0, game.movesLeft)
        assertEquals(GameStatus.Lost, game.status)
    }

    @Test
    fun victoryWinsOverDefeatOnLastMove() {
        val game = session(simpleGrid, *calmRefill, maxMoves = 1, objectives = listOf(TileObjective(A, 3)))
        game.play(simpleSwap)
        assertEquals(0, game.movesLeft)
        assertEquals(GameStatus.Won, game.status)
    }

    @Test
    fun victoryReachedThroughChainReaction() {
        val objectives = listOf(TileObjective(A, 3), TileObjective(E, 3))
        val game = session(simpleGrid, E, E, E, *calmRefill, maxMoves = 1, objectives = objectives)
        game.play(simpleSwap)
        assertEquals(GameStatus.Won, game.status)
    }

    @Test
    fun movesAreIgnoredAfterDefeat() {
        val game = session(simpleGrid, *calmRefill, maxMoves = 1, objectives = listOf(TileObjective(A, 10)))
        game.play(simpleSwap)
        val fieldAfterDefeat = game.field.toString()

        val result = game.play(Position(0, 0), Position(0, 1))
        assertEquals(TurnOutcome.Ignored, result.outcome)
        assertEquals(0, game.movesLeft)
        assertEquals(60, game.score)
        assertEquals(fieldAfterDefeat, game.field.toString())
    }

    // --- Rejouer, mélanger ---

    @Test
    fun restartRestoresGridReserveAndCounters() {
        val reserve = "[A, B, C]"
        val level = Level(simpleGrid, reserve, 1, listOf(TileObjective(A, 10)), randomTileSource = { E })
        val game = GameSession(level)
        game.play(simpleSwap)
        assertEquals(GameStatus.Lost, game.status)

        game.restart()
        assertEquals(Level(simpleGrid).field.toString(), game.field.toString())
        assertEquals("[A, B, C]", level.reserve.toString())
        assertEquals(0, game.score)
        assertEquals(1, game.movesLeft)
        assertEquals(0, game.collectedCount(A))
        assertEquals(GameStatus.Playing, game.status)
        assertEquals(TurnOutcome.Played, game.play(simpleSwap).outcome)
    }

    @Test
    fun shuffleGivesGridWithoutAnyAlignment() {
        // Source qui proposerait des alignements partout : A A A B B B C C C…
        val sequence = listOf(A, A, A, B, B, B, C, C, C, D, D, D, E, E, E)
        var index = 0
        // La réserve fournit un remplissage calme pour le coup ; la séquence ne sert qu'au mélange.
        val level = Level(simpleGrid, "[E, D, A]", 5, listOf(TileObjective(A, 10)), randomTileSource = {
            sequence[index++ % sequence.size]
        })
        val game = GameSession(level)
        game.play(simpleSwap)

        game.shuffle()
        val mechanics = GameMechanics(game.field)
        (0 until 3).forEach { column ->
            (0 until 3).forEach { row ->
                assertTrue(game.field[column, row].isTile())
                assertTrue(!mechanics.isInRowWithThree(Position(column, row)), "alignement en ($column, $row)\n$game")
            }
        }
        assertEquals(0, game.score)
        assertEquals(5, game.movesLeft)
        assertEquals(0, game.collectedCount(A))
        assertEquals(GameStatus.Playing, game.status)
    }

    @Test
    fun movesAreIgnoredAfterVictory() {
        val game = session(simpleGrid, *calmRefill, objectives = listOf(TileObjective(A, 3)))
        game.play(simpleSwap)
        assertEquals(TurnOutcome.Ignored, game.play(Position(0, 0), Position(0, 1)).outcome)
    }
}
