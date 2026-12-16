package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid
import kotlin.test.Test
import kotlin.test.assertEquals

class TileCellTest {
    @Test
    fun storesTileAndPositionAsADataClass() {
        val position = PositionGrid.Position(column = 2, row = 3)
        val cell = TileCell(Tile.C, position)

        assertEquals(Tile.C, cell.tile)
        assertEquals(position, cell.position)
        assertEquals(TileCell(Tile.C, position), cell)
    }
}
