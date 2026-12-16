package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LevelTest {

    /** Source « hasard » déterministe pour les tests. */
    private fun scriptedRandom(vararg tiles: Tile): () -> Tile {
        val remaining = tiles.toMutableList()
        return { remaining.removeAt(0) }
    }

    @Test
    fun fieldIsReadFromLevelData() {
        val level = Level("[A, B]\n[C, D]")
        assertEquals("[A, B]\n[C, D]", level.field.toString())
    }

    @Test
    fun reserveIsReadFromReserveData() {
        val level = Level("[A, B]", "[C,D]\n[E,A]")
        assertEquals("[C, D]\n[E, A]", level.reserve.toString())
    }

    @Test
    fun noReserveByDefault() {
        assertNull(Level("[A]").reserve)
    }

    @Test
    fun nextTileTakesLowestTileAndShiftsColumnDown() {
        val level = Level("[A, A, A, A]", "[B, D, E, A]\n[A, B, D, E]")
        assertEquals(Tile.A, level.getNextTile(0))
        assertEquals(Tile.B, level.getNextTile(0))
        assertEquals("[H, D, E, A]\n[H, B, D, E]", level.reserve.toString())
    }

    @Test
    fun nextTileAfterOneDrawShowsShiftedColumn() {
        val level = Level("[A, A]", "[B, D]\n[A, B]")
        level.getNextTile(1)
        assertEquals("[B, H]\n[A, D]", level.reserve.toString())
    }

    @Test
    fun nextTileIsRandomWhenReserveColumnIsEmpty() {
        val level = Level("[A, A]", "[B, D]\n[A, B]", randomTileSource = scriptedRandom(Tile.E, Tile.C))
        assertEquals(Tile.A, level.getNextTile(0))
        assertEquals(Tile.B, level.getNextTile(0))
        assertEquals(Tile.E, level.getNextTile(0))
        assertEquals(Tile.C, level.getNextTile(0))
        assertEquals("[H, D]\n[H, B]", level.reserve.toString())
    }

    @Test
    fun nextTileIsRandomWithoutReserve() {
        val level = Level("[A]", randomTileSource = scriptedRandom(Tile.D))
        assertEquals(Tile.D, level.getNextTile(0))
    }

    @Test
    fun nextTileIsRandomForColumnOutsideReserve() {
        val level = Level("[A, A, A]", "[B]", randomTileSource = scriptedRandom(Tile.C))
        assertEquals(Tile.C, level.getNextTile(2))
        assertEquals("[B]", level.reserve.toString())
    }

    @Test
    fun columnsOfReserveAreIndependent() {
        val level = Level("[A, A]", "[B, D]\n[A, E]")
        assertEquals(Tile.E, level.getNextTile(1))
        assertEquals(Tile.A, level.getNextTile(0))
        assertEquals(Tile.D, level.getNextTile(1))
        assertEquals(Tile.B, level.getNextTile(0))
    }

    @Test
    fun defaultsAreThoseOfTheGameLevel() {
        val level = Level("[A]", "[B]")
        assertEquals(42, level.maxMoves)
        assertEquals(
            listOf(Level.TileObjective(Tile.A, 18), Level.TileObjective(Tile.C, 22)),
            level.objectives,
        )
    }

    @Test
    fun gameLevelMatchesSpecification() {
        val level = Level.createDefault()
        assertEquals(5, level.field.columnsSize)
        assertEquals(9, level.field.rowSize)
        assertEquals(
            """
            [D, B, A, B, D]
            [B, E, C, A, B]
            [B, E, C, C, B]
            [C, C, E, C, D]
            [B, B, C, A, D]
            [A, C, B, E, E]
            [D, E, E, B, A]
            [E, D, A, E, C]
            [E, A, D, C, B]
            """.trimIndent(),
            level.field.toString(),
        )
        assertEquals("[E, C, B, A, D]\n[D, A, E, C, B]", level.reserve.toString())
        assertEquals(42, level.maxMoves)
    }

    @Test
    fun gameLevelReserveGivesBottomRowFirst() {
        val level = Level.createDefault()
        assertEquals(listOf(Tile.D, Tile.A, Tile.E, Tile.C, Tile.B), (0 until 5).map { level.getNextTile(it) })
        assertEquals(listOf(Tile.E, Tile.C, Tile.B, Tile.A, Tile.D), (0 until 5).map { level.getNextTile(it) })
    }
}
