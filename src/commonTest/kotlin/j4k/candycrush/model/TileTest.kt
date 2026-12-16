package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TileTest {

    private val candies = listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E)
    private val nonCandies = listOf(Tile.Wall, Tile.Hole, Tile.OutOfSpace)

    @Test
    fun valuesAreInTheRequiredOrder() {
        assertEquals(
            listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.Wall, Tile.Hole, Tile.OutOfSpace),
            Tile.values().toList(),
        )
    }

    @Test
    fun candiesAreTiles() {
        candies.forEach {
            assertTrue(it.isTile(), "$it devrait être un bonbon")
            assertFalse(it.isNotTile(), "$it devrait être un bonbon")
        }
    }

    @Test
    fun wallHoleAndOutOfSpaceAreNotTiles() {
        nonCandies.forEach {
            assertFalse(it.isTile(), "$it ne devrait pas être un bonbon")
            assertTrue(it.isNotTile(), "$it ne devrait pas être un bonbon")
        }
    }

    @Test
    fun onlyHoleIsHole() {
        assertTrue(Tile.Hole.isHole())
        Tile.values().filter { it != Tile.Hole }.forEach { assertFalse(it.isHole(), "$it n'est pas un trou") }
    }

    @Test
    fun shortNameIsFirstLetter() {
        assertEquals(
            listOf("A", "B", "C", "D", "E", "W", "H", "O"),
            Tile.values().map { it.shortName() },
        )
    }

    @Test
    fun getTileIsInverseOfShortName() {
        Tile.values().forEach { assertEquals(it, Tile.getTile(it.shortName())) }
    }

    @Test
    fun getTileRejectsUnknownLetter() {
        assertFailsWith<IllegalArgumentException> { Tile.getTile("X") }
        assertFailsWith<IllegalArgumentException> { Tile.getTile("") }
        assertFailsWith<IllegalArgumentException> { Tile.getTile("a") }
    }

    @Test
    fun randomTileIsAlwaysACandy() {
        repeat(200) { assertTrue(Tile.randomTile().isTile()) }
    }

    @Test
    fun tileCellHoldsTileAndPosition() {
        val position = PositionGrid.Position(column = 2, row = 3)
        val cell = TileCell(Tile.C, position)
        assertEquals(Tile.C, cell.tile)
        assertEquals(position, cell.position)
        assertEquals(TileCell(Tile.C, PositionGrid.Position(2, 3)), cell)
        assertNotEquals(TileCell(Tile.D, position), cell)
    }
}
