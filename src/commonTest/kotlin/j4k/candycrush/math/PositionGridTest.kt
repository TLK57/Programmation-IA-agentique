package j4k.candycrush.math

import j4k.candycrush.pos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PositionGridTest {

    private val grid = PositionGrid(x = 100, y = 200, columns = 5, rows = 9, tileSize = 50)

    @Test
    fun getPositionGivesTopLeftCornerOfCell() {
        val point = grid.getPosition(2, 3)
        assertEquals(200.0, point.x)
        assertEquals(350.0, point.y)
    }

    @Test
    fun getFieldGivesCellContainingPixel() {
        assertEquals(pos(0, 0), grid.getField(100, 200))
        assertEquals(pos(0, 0), grid.getField(149, 249))
        assertEquals(pos(1, 1), grid.getField(150, 250))
        assertEquals(pos(4, 8), grid.getField(349, 649))
    }

    @Test
    fun getFieldOutsideTheGridGivesOffGridPosition() {
        assertFalse(grid.isOnGrid(grid.getField(99, 220)))
        assertFalse(grid.isOnGrid(grid.getField(120, 650)))
    }

    @Test
    fun isOnGridChecksBounds() {
        assertTrue(grid.isOnGrid(pos(0, 0)))
        assertTrue(grid.isOnGrid(pos(4, 8)))
        assertFalse(grid.isOnGrid(pos(5, 0)))
        assertFalse(grid.isOnGrid(pos(0, 9)))
        assertFalse(grid.isOnGrid(pos(-1, 0)))
    }

    @Test
    fun positionDefaultsToOrigin() {
        assertEquals(PositionGrid.Position(0, 0), PositionGrid.Position())
    }
}
