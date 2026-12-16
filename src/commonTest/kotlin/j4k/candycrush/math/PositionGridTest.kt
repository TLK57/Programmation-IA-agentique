package j4k.candycrush.math

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PositionGridTest {

    private val grid = PositionGrid(x = 10, y = 250, columns = 5, rows = 9, tileSize = 100)

    @Test
    fun positionDefaultsToOrigin() {
        assertEquals(PositionGrid.Position(0, 0), PositionGrid.Position())
    }

    @Test
    fun positionEquality() {
        assertEquals(PositionGrid.Position(column = 1, row = 2), PositionGrid.Position(1, 2))
    }

    @Test
    fun getPositionReturnsTopLeftCornerOfCell() {
        val point = grid.getPosition(2, 3)
        assertEquals(210.0, point.x)
        assertEquals(550.0, point.y)
    }

    @Test
    fun getPositionDoesNotCheckBounds() {
        val point = grid.getPosition(-1, 20)
        assertEquals(-90.0, point.x)
        assertEquals(2250.0, point.y)
    }

    @Test
    fun getPositionWithDefaultOrigin() {
        val point = PositionGrid(columns = 3, rows = 3, tileSize = 50).getPosition(1, 2)
        assertEquals(50.0, point.x)
        assertEquals(100.0, point.y)
    }

    @Test
    fun getFieldFindsCellContainingPixel() {
        assertEquals(PositionGrid.Position(0, 0), grid.getField(10, 250))
        assertEquals(PositionGrid.Position(0, 0), grid.getField(109, 349))
        assertEquals(PositionGrid.Position(1, 1), grid.getField(110, 350))
        assertEquals(PositionGrid.Position(4, 8), grid.getField(509, 1149))
    }

    @Test
    fun isOnGridAcceptsCellsInside() {
        assertTrue(grid.isOnGrid(PositionGrid.Position(0, 0)))
        assertTrue(grid.isOnGrid(PositionGrid.Position(4, 8)))
    }

    @Test
    fun isOnGridRejectsCellsOutside() {
        assertFalse(grid.isOnGrid(PositionGrid.Position(-1, 0)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(0, -1)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(5, 0)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(0, 9)))
    }
}
