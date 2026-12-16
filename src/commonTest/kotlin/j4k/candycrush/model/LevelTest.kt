package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LevelTest {
    @Test
    fun takesReserveTilesFromBottomAndShiftsRemainingTilesDown() {
        val level = Level(
            "[A, B, C, D]\n[A, B, C, D]",
            "[B, D, E, A]\n[A, B, D, E]"
        )
        val reserve = level.reserve!!

        assertEquals(Tile.A, level.getNextTile(0))
        assertEquals("[H, D, E, A]\n[B, B, D, E]", reserve.toString())
        assertEquals(Tile.B, level.getNextTile(0))
        assertEquals("[H, D, E, A]\n[H, B, D, E]", reserve.toString())
        assertEquals(Tile.B, level.getNextTile(1))
        assertEquals(Tile.D, level.getNextTile(1))
    }

    @Test
    fun usesRandomCandyAfterReserveColumnIsEmpty() {
        val level = Level("[A]\n[B]", "[H]\n[H]")

        repeat(30) {
            assertTrue(level.getNextTile(0).isTile())
        }
    }

    @Test
    fun defaultLevelContainsSpecifiedGridReserveAndGoals() {
        val level = Level.defaultLevel()

        assertEquals(5, level.field.columnsSize)
        assertEquals(9, level.field.rowSize)
        assertEquals(Level.DEFAULT_LEVEL_DATA.replace(',', ", "), level.field.toString())
        assertEquals(42, level.maxMoves)
        assertEquals(
            listOf(
                Level.TileObjective(Tile.A, 18),
                Level.TileObjective(Tile.C, 22)
            ),
            level.tileObjectives
        )
        assertEquals("[E, C, B, A, D]\n[D, A, E, C, B]", level.reserve.toString())
    }
}
