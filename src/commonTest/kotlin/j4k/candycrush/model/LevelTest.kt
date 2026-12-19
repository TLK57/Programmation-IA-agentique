package j4k.candycrush.model

import j4k.candycrush.GameMechanics
import j4k.candycrush.sequenceOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LevelTest {

    @Test
    fun reserveGivesLowestTileFirstAndShiftsDown() {
        val level = Level("[A, B, C, D]", "[B, D, E, A]\n[A, B, D, E]")
        assertEquals(Tile.A, level.getNextTile(0))
        assertEquals("[H, D, E, A]\n[B, B, D, E]", level.reserve.toString())
        assertEquals(Tile.B, level.getNextTile(0))
        assertEquals("[H, D, E, A]\n[H, B, D, E]", level.reserve.toString())
    }

    @Test
    fun emptyReserveColumnFallsBackToTileSupplier() {
        val level = Level("[A, B]", "[H, C]\n[D, E]", tileSupplier = sequenceOf(Tile.B, Tile.A))
        assertEquals(Tile.D, level.getNextTile(0))
        assertEquals(Tile.B, level.getNextTile(0))
        assertEquals(Tile.E, level.getNextTile(1))
        assertEquals(Tile.C, level.getNextTile(1))
        assertEquals(Tile.A, level.getNextTile(1))
    }

    @Test
    fun levelWithoutReserveUsesTileSupplier() {
        val level = Level("[A, B]", tileSupplier = sequenceOf(Tile.E))
        assertNull(level.reserve)
        assertEquals(Tile.E, level.getNextTile(0))
    }

    @Test
    fun fieldIsReadFromLevelData() {
        val level = Level("[A, B]\n[C, D]", null)
        assertEquals("[A, B]\n[C, D]", level.field.toString())
    }

    @Test
    fun defaultParametersMatchTheLevelOfTheSpecification() {
        val level = Level(DefaultLevel.GRID, DefaultLevel.RESERVE)
        assertEquals(42, level.maxMoves)
        assertEquals(listOf(Level.TileObjective(Tile.A, 18), Level.TileObjective(Tile.C, 22)), level.objectives)
        assertEquals(5, level.field.columnsSize)
        assertEquals(9, level.field.rowSize)
        assertEquals("[D, B, A, B, D]", level.field.getRow(0).toString())
        assertEquals("[E, A, D, C, B]", level.field.getRow(8).toString())
    }

    @Test
    fun defaultReserveFeedsEachColumnBeforeRandom() {
        val level = DefaultLevel.create(tileSupplier = sequenceOf(Tile.A))
        assertEquals(listOf(Tile.D, Tile.E), List(2) { level.getNextTile(0) })
        assertEquals(listOf(Tile.B, Tile.D), List(2) { level.getNextTile(4) })
        assertEquals(Tile.A, level.getNextTile(0))
    }

    // --- Niveau 2 ---

    @Test
    fun secondLevelMatchesItsSpecification() {
        val level = SecondLevel.create()
        assertEquals(30, level.maxMoves)
        assertEquals(listOf(Level.TileObjective(Tile.B, 15), Level.TileObjective(Tile.E, 15)), level.objectives)
        assertEquals(6, level.field.columnsSize)
        assertEquals(8, level.field.rowSize)
        assertEquals("[C, B, D, A, A, E]", level.field.getRow(0).toString())
        assertEquals("[E, B, A, E, A, A]", level.field.getRow(7).toString())
        assertEquals("[E, B, D, E, D, C]\n[D, E, D, C, C, B]", level.reserve.toString())
    }

    @Test
    fun secondLevelStartsWithoutAlignment() {
        assertTrue(GameMechanics(SecondLevel.create().field).findAllAlignedPositions().isEmpty())
    }

    @Test
    fun secondLevelReserveFeedsEachColumnBeforeRandom() {
        val level = SecondLevel.create(tileSupplier = sequenceOf(Tile.A))
        assertEquals(listOf(Tile.D, Tile.E), List(2) { level.getNextTile(0) })
        assertEquals(listOf(Tile.B, Tile.C), List(2) { level.getNextTile(5) })
        assertEquals(Tile.A, level.getNextTile(5))
    }

    @Test
    fun levelsAreLevelOneThenLevelTwo() {
        val levels = Levels.factories().map { it() }
        assertEquals(2, levels.size)
        assertEquals(DefaultLevel.OBJECTIVES, levels[0].objectives)
        assertEquals(DefaultLevel.GRID.replace(",", ", "), levels[0].field.toString())
        assertEquals(SecondLevel.OBJECTIVES, levels[1].objectives)
        assertEquals(SecondLevel.GRID.replace(",", ", "), levels[1].field.toString())
    }
}
