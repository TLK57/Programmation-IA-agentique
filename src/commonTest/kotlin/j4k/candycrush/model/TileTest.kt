package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class TileTest {
    @Test fun valuesAndShortNames() {
        assertEquals(listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E, Tile.Wall, Tile.Hole, Tile.OutOfSpace), Tile.values().toList())
        Tile.values().forEach { assertEquals(it, Tile.getTile(it.shortName())) }
        assertFailsWith<IllegalArgumentException> { Tile.getTile("?") }
        assertTrue(Tile.A.isTile()); assertFalse(Tile.Wall.isTile()); assertTrue(Tile.Hole.isHole())
        assertTrue(Tile.OutOfSpace.isNotTile())
    }

    @Test fun randomTileIsCandy() {
        repeat(100) { assertTrue(Tile.randomTile().isTile()) }
    }
}
