package j4k.candycrush

import j4k.candycrush.math.PositionGrid
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameLogicTest {
    private fun p(column: Int, row: Int) = PositionGrid.Position(column, row)

    @Test fun notationAndBounds() {
        val f = GameField.fromString("  [A,B, H]\n\n [C, D, E] ")
        assertEquals("[A, B, H]\n[C, D, E]", f.toString())
        assertEquals(Tile.OutOfSpace, f[-1, 0]); assertEquals(Tile.OutOfSpace, f[0, 9])
        assertEquals(Tile.OutOfSpace, f[0][9]); assertEquals(f, f.clone())
        f[0][0] = "E"; assertEquals(Tile.A, GameField.fromString("[A]\n[B]")[0,0])
    }

    @Test fun swapValidityAndRuns() {
        val f = GameField.fromString("[A, A, A, A, A, A]\n[B, H, C, B, D, E]\n[A, C, D, E, B, C]")
        val g = GameMechanics(f)
        assertEquals(6, g.getHorizontalSurroundings(p(2,0)).size)
        assertFalse(g.isSwapAllowed(p(0,0), p(5,0)))
        assertEquals(6, g.getConnectedTiles(p(2,0)).size)
        assertEquals(1, g.getHorizontalSurroundings(p(1,1)).size)
        assertFalse(g.isInRowWithThree(p(1,1)))
        val swap = GameField.fromString("[A, B, A]\n[C, A, D]\n[B, C, E]")
        assertTrue(GameMechanics(swap).isSwapAllowed(p(1,0), p(1,1)))
        val before = swap.toString(); assertEquals(before, swap.toString())
    }

    @Test fun verticalCrossAndDropAndInsertion() {
        val f = GameField.fromString("[A, B, C]\n[A, B, H]\n[A, H, C]\n[H, B, C]")
        val g = GameMechanics(f)
        assertEquals(4, g.getVerticalSurroundings(p(1,1)).size)
        assertEquals(listOf(GameMechanics.Move(p(1,2),p(1,1)), GameMechanics.Move(p(1,1),p(1,0))), g.dropToGround(1))
        val moves = g.getNewTileMoves { Tile.E }
        assertTrue(moves.zipWithNext().all { (a,b) -> a.target.row >= b.target.row })
        assertTrue(moves.isNotEmpty()); g.insert(moves)
        assertTrue(g.listEmptyCells().isEmpty())
        val hole = GameField.fromString("[A, A, A]\n[B, B, B]\n[C, C, C]")
        assertEquals(6, GameMechanics(hole).getConnectedTiles(p(1,1)).size)
    }

    @Test fun reserveAndProgress() {
        val level = Level("[A]", "[B, D, E, A]\n[A, B, D, E]")
        assertEquals(Tile.A, level.getNextTile(0)); assertEquals(Tile.B, level.getNextTile(0))
        assertEquals("[H, D, E, A]\n[H, B, D, E]", level.reserve.toString())
        val state = GameProgress(listOf(Level.TileObjective(Tile.A, 3), Level.TileObjective(Tile.C, 2)), 1)
        assertEquals(120, state.clearWave(mapOf(Tile.A to 3), 2))
        assertEquals(120, state.score); assertEquals(0, state.remainingGoals[Tile.A])
        assertEquals(GameProgress.Outcome.Victory, state.outcome())
        val lost = GameProgress(listOf(Level.TileObjective(Tile.C, 1)), 1)
        lost.spendMove(); assertEquals(GameProgress.Outcome.Defeat, lost.outcome())
    }

    @Test fun positionMapping() {
        val grid = PositionGrid(10,20,5,9,100)
        assertEquals(210.0, grid.getPosition(2,1).x); assertEquals(120.0, grid.getPosition(2,1).y)
        assertEquals(p(2,1), grid.getField(210,120)); assertTrue(grid.isOnGrid(p(4,8)))
    }
}
