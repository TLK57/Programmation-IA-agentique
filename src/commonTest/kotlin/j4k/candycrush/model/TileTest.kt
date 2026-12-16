package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TileTest {

    @Test
    fun valuesAreInImposedOrder() {
        assertEquals(
            listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.Wall, Tile.Hole, Tile.OutOfSpace),
            Tile.values().toList(),
        )
    }

    @Test
    fun onlyCandiesAreTiles() {
        Tile.CANDIES.forEach { assertTrue(it.isTile()); assertFalse(it.isNotTile()) }
        listOf(Tile.Wall, Tile.Hole, Tile.OutOfSpace).forEach { assertFalse(it.isTile()); assertTrue(it.isNotTile()) }
    }

    @Test
    fun onlyHoleIsHole() {
        assertTrue(Tile.Hole.isHole())
        Tile.values().filter { it != Tile.Hole }.forEach { assertFalse(it.isHole()) }
    }

    @Test
    fun shortNameIsFirstLetter() {
        assertEquals(listOf("A", "B", "C", "D", "E", "W", "H", "O"), Tile.values().map { it.shortName() })
    }

    @Test
    fun getTileIsInverseOfShortName() {
        Tile.values().forEach { assertEquals(it, Tile.getTile(it.shortName())) }
    }

    @Test
    fun getTileRejectsUnknownLetter() {
        assertFailsWith<IllegalArgumentException> { Tile.getTile("X") }
    }

    @Test
    fun randomTileIsAlwaysACandy() {
        repeat(100) { assertTrue(Tile.randomTile().isTile()) }
    }
}
