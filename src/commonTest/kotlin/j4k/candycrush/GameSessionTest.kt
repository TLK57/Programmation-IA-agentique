package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class GameSessionTest {
    @Test
    fun scoresEachUniqueCandyInAnIntersectingMatchOnlyOnce() {
        val level = Level(
            "[C, D, A, E]\n[A, A, B, A]\n[D, C, A, B]",
            maxMoves = 5,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 20))
        )
        val refills = listOf(Tile.A, Tile.C, Tile.D, Tile.D, Tile.B)
        var next = 0
        val session = GameSession(level) { refills[next++] }

        val waves = session.playSwap(Position(2, 1), Position(3, 1))

        assertEquals(1, waves.size)
        assertEquals(5, waves.single().removedTiles.size)
        assertEquals(2, waves.single().multiplier)
        assertEquals(200, waves.single().points)
        assertEquals(200, session.score)
        assertEquals(5, session.objectives.single().collected)
    }

    @Test
    fun scoresChainReactionAtIncreasingMultipliers() {
        val level = Level(
            "[A, B, A]\n[C, A, D]\n[E, B, C]",
            maxMoves = 5,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 99))
        )
        val refills = listOf(Tile.E, Tile.E, Tile.E, Tile.E, Tile.E, Tile.A, Tile.B, Tile.C)
        var next = 0
        val session = GameSession(level) { refills[next++] }

        val waves = session.playSwap(Position(1, 0), Position(1, 1))

        assertEquals(listOf(1, 2), waves.map { it.multiplier })
        assertEquals(listOf(3, 3), waves.map { it.removedTiles.size })
        assertEquals(listOf(60, 120), waves.map { it.points })
        assertEquals(180, session.score)
        assertEquals(4, session.movesRemaining)
    }

    @Test
    fun winsWhenObjectivesAreReached() {
        val level = Level(
            "[A, B, A]\n[C, A, D]\n[E, B, C]",
            maxMoves = 2,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 3))
        )
        val session = GameSession(level, repeatingTiles(Tile.D, Tile.E, Tile.B, Tile.C))

        session.playSwap(Position(1, 0), Position(1, 1))

        assertEquals(GameSession.Outcome.Victory, session.outcome)
        assertEquals(0, session.objectives.single().remaining)
        assertEquals(1, session.movesRemaining)
    }

    @Test
    fun defeatOccursWhenLastMoveDoesNotReachAllObjectives() {
        val level = Level(
            "[A, B, A]\n[C, A, D]\n[E, B, C]",
            maxMoves = 1,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 4))
        )
        val session = GameSession(level, repeatingTiles(Tile.D, Tile.E, Tile.B, Tile.C))

        session.playSwap(Position(1, 0), Position(1, 1))

        assertEquals(GameSession.Outcome.Defeat, session.outcome)
        assertEquals(0, session.movesRemaining)
        assertEquals(1, session.objectives.single().remaining)
    }

    @Test
    fun victoryTakesPrecedenceWhenObjectivesAreReachedOnLastMove() {
        val level = Level(
            "[A, B, A]\n[C, A, D]\n[E, B, C]",
            maxMoves = 1,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 3))
        )
        val session = GameSession(level, repeatingTiles(Tile.D, Tile.E, Tile.B, Tile.C))

        session.playSwap(Position(1, 0), Position(1, 1))

        assertEquals(GameSession.Outcome.Victory, session.outcome)
        assertEquals(0, session.movesRemaining)
    }

    @Test
    fun replayRestoresLevelAndCounters() {
        val level = Level(
            "[A, B, A]\n[C, A, D]\n[E, B, C]",
            "[A, B]\n[C, D]",
            maxMoves = 2,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 99))
        )
        val session = GameSession(level, repeatingTiles(Tile.D, Tile.E, Tile.B, Tile.C))
        session.playSwap(Position(1, 0), Position(1, 1))
        level.reserve!![0, 0] = Tile.E

        session.replay()

        assertEquals(2, session.movesRemaining)
        assertEquals(0, session.score)
        assertEquals(GameSession.Outcome.InProgress, session.outcome)
        assertEquals("[A, B, A]\n[C, A, D]\n[E, B, C]", level.field.toString())
        assertEquals("[A, B]\n[C, D]", level.reserve.toString())
        assertEquals(99, session.objectives.single().remaining)
    }

    @Test
    fun newGridResetsCountersAndContainsNoMatches() {
        val level = Level(
            "[A, B, A]\n[C, A, D]\n[E, B, C]",
            maxMoves = 2,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 99))
        )
        val session = GameSession(level, repeatingTiles(Tile.D, Tile.E, Tile.B, Tile.C))
        session.playSwap(Position(1, 0), Position(1, 1))
        var index = 0
        val tiles = Tile.values().take(5)

        session.newGrid { tiles[index++ % tiles.size] }

        val mechanics = GameMechanics(level.field)
        for (row in 0 until level.field.rowSize) {
            for (column in 0 until level.field.columnsSize) {
                assertFalse(mechanics.isInRowWithThree(Position(column, row)))
            }
        }
        assertEquals(0, session.score)
        assertEquals(2, session.movesRemaining)
        assertEquals(99, session.objectives.single().remaining)
        assertEquals(GameSession.Outcome.InProgress, session.outcome)
    }

    @Test
    fun newGridRecoversFromARepeatedCandySourceWithoutCreatingMatches() {
        val level = Level(
            "[A, B, A]\n[C, A, D]\n[E, B, C]",
            maxMoves = 2,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 10))
        )
        val session = GameSession(level)

        session.newGrid { Tile.A }

        val mechanics = GameMechanics(level.field)
        for (row in 0 until level.field.rowSize) {
            for (column in 0 until level.field.columnsSize) {
                assertFalse(mechanics.isInRowWithThree(Position(column, row)))
            }
        }
    }

    private fun repeatingTiles(vararg tiles: Tile): (Int) -> Tile {
        var next = 0
        return { tiles[next++ % tiles.size] }
    }
}
