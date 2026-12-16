package j4k.candycrush.math

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PositionGridTest {
    @Test
    fun convertsGridPositionsToPixelCoordinates() {
        val grid = PositionGrid(x = 12, y = 30, columns = 5, rows = 9, tileSize = 40)

        assertEquals(12.0, grid.getPosition(0, 0).x)
        assertEquals(30.0, grid.getPosition(0, 0).y)
        assertEquals(92.0, grid.getPosition(2, 3).x)
        assertEquals(150.0, grid.getPosition(2, 3).y)
        assertEquals(252.0, grid.getPosition(6, 9).x)
        assertEquals(390.0, grid.getPosition(6, 9).y)
    }

    @Test
    fun mapsPixelsToTheirGridCells() {
        val grid = PositionGrid(x = 12, y = 30, columns = 5, rows = 9, tileSize = 40)

        assertEquals(PositionGrid.Position(0, 0), grid.getField(12, 30))
        assertEquals(PositionGrid.Position(2, 3), grid.getField(111, 189))
        assertEquals(PositionGrid.Position(5, 9), grid.getField(212, 390))
        assertEquals(PositionGrid.Position(-1, -1), grid.getField(11, 29))
    }

    @Test
    fun checksGridBounds() {
        val grid = PositionGrid(columns = 5, rows = 9, tileSize = 40)

        assertTrue(grid.isOnGrid(PositionGrid.Position(0, 0)))
        assertTrue(grid.isOnGrid(PositionGrid.Position(4, 8)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(-1, 0)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(5, 0)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(0, -1)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(0, 9)))
    }
}
