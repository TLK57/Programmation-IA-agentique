package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TileTest {
    @Test
    fun valuesAndPropertiesMatchTheContract() {
        assertEquals(
            listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.Wall, Tile.Hole, Tile.OutOfSpace),
            Tile.values().toList()
        )

        Tile.values().forEach { tile ->
            assertEquals(tile in listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E), tile.isTile())
            assertEquals(!tile.isTile(), tile.isNotTile())
            assertEquals(tile == Tile.Hole, tile.isHole())
            assertEquals(tile.name.take(1), tile.shortName())
        }
    }

    @Test
    fun shortNamesRoundTripAndUnknownNamesFail() {
        Tile.values().forEach { tile ->
            assertEquals(tile, Tile.getTile(tile.shortName()))
        }
        assertFailsWith<IllegalArgumentException> { Tile.getTile("X") }
        assertFailsWith<IllegalArgumentException> { Tile.getTile("a") }
    }

    @Test
    fun randomTileIsAlwaysARegularCandy() {
        repeat(100) {
            assertTrue(Tile.randomTile().isTile())
        }
    }
}
