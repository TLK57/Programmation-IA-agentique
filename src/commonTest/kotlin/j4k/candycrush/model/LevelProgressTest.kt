package j4k.candycrush.model

import kotlin.test.*

class LevelProgressTest {
    private fun level(moves: Int = 3) = Level("[A, B]", moves = moves, objectives = listOf(TileObjective(Tile.A, 3)))

    @Test fun wavePointsAndObjectives() {
        val level = level()
        level.recordWave(listOf(Tile.A, Tile.B, Tile.A), 1)
        assertEquals(60, level.score)
        assertEquals(1, level.objectiveRemaining[Tile.A])
        level.recordWave(listOf(Tile.A, Tile.A), 2)
        assertEquals(140, level.score)
        assertEquals(0, level.objectiveRemaining[Tile.A])
    }

    @Test fun chainMultiplierAddsWavePoints() {
        val level = level()
        level.recordWave(List(3) { Tile.B }, 1)
        level.recordWave(List(4) { Tile.C }, 2)
        level.recordWave(List(3) { Tile.D }, 3)
        assertEquals(400, level.score)
    }

    @Test fun winLoseAndWinOnLastMove() {
        val won = level()
        won.recordWave(List(3) { Tile.A }, 1)
        won.finishTurn()
        assertEquals(Level.Result.WON, won.result)

        val lost = level(1)
        lost.recordWave(listOf(Tile.B), 1)
        lost.finishTurn()
        assertEquals(Level.Result.LOST, lost.result)
        assertEquals(0, lost.movesRemaining)

        val lastMoveWin = level(1)
        lastMoveWin.recordWave(List(3) { Tile.A }, 1)
        lastMoveWin.finishTurn()
        assertEquals(Level.Result.WON, lastMoveWin.result)
    }
}
