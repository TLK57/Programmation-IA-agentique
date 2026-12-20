package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid
import kotlin.test.Test
import kotlin.test.assertEquals

class TileCellTest {

    @Test
    fun stockeLeBonbonEtLaPosition() {
        val position = PositionGrid.Position(column = 2, row = 4)
        val cell = TileCell(tile = Tile.C, position = position)

        assertEquals(Tile.C, cell.tile)
        assertEquals(position, cell.position)
        assertEquals(TileCell(Tile.C, PositionGrid.Position(2, 4)), cell)
    }
}
