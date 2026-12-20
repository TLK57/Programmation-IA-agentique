package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TileTest {

    @Test
    fun valeursDansLOrdreImpose() {
        val expected = listOf(
            Tile.A,
            Tile.B,
            Tile.C,
            Tile.D,
            Tile.E,
            Tile.Wall,
            Tile.Hole,
            Tile.OutOfSpace
        )
        assertEquals(expected, Tile.values().toList())
    }

    @Test
    fun isTileEtIsNotTile() {
        val candies = listOf(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E)
        val nonCandies = listOf(Tile.Wall, Tile.Hole, Tile.OutOfSpace)

        candies.forEach { tile ->
            assertTrue(tile.isTile(), "$tile devrait être un bonbon")
            assertFalse(tile.isNotTile(), "$tile ne devrait pas être isNotTile")
        }
        nonCandies.forEach { tile ->
            assertFalse(tile.isTile(), "$tile ne devrait pas être un bonbon")
            assertTrue(tile.isNotTile(), "$tile devrait être isNotTile")
        }
    }

    @Test
    fun isHoleSeulementPourHole() {
        assertTrue(Tile.Hole.isHole())
        Tile.values().filter { it != Tile.Hole }.forEach { tile ->
            assertFalse(tile.isHole(), "$tile ne devrait pas être un trou")
        }
    }

    @Test
    fun shortNameEtGetTile() {
        val mapping = mapOf(
            "A" to Tile.A,
            "B" to Tile.B,
            "C" to Tile.C,
            "D" to Tile.D,
            "E" to Tile.E,
            "W" to Tile.Wall,
            "H" to Tile.Hole,
            "O" to Tile.OutOfSpace
        )

        mapping.forEach { (shortName, tile) ->
            assertEquals(shortName, tile.shortName())
            assertEquals(tile, Tile.getTile(shortName))
        }
    }

    @Test
    fun getTileInconnuLeveIllegalArgumentException() {
        assertFailsWith<IllegalArgumentException> { Tile.getTile("X") }
        assertFailsWith<IllegalArgumentException> { Tile.getTile("") }
        assertFailsWith<IllegalArgumentException> { Tile.getTile("a") }
    }

    @Test
    fun randomTileRenvoieUnBonbonValide() {
        repeat(20) {
            assertTrue(Tile.randomTile().isTile())
        }
    }
}
