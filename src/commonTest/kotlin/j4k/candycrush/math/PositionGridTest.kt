package j4k.candycrush.math

import com.soywiz.korma.geom.Point
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests unitaires pour [PositionGrid].
 */
class PositionGridTest {

    @Test
    fun testPixelAndCellConversionAndBounds() {
        val grid = PositionGrid(x = 100, y = 250, columns = 5, rows = 9, tileSize = 120)

        assertEquals(Point(100, 250), grid.getPosition(0, 0))
        assertEquals(Point(340, 490), grid.getPosition(2, 2))

        assertEquals(PositionGrid.Position(0, 0), grid.getField(100, 250))
        assertEquals(PositionGrid.Position(0, 0), grid.getField(219, 369))
        assertEquals(PositionGrid.Position(2, 1), grid.getField(350, 380))

        assertEquals(PositionGrid.Position(-1, 0), grid.getField(99, 250))
        assertEquals(PositionGrid.Position(0, -1), grid.getField(100, 249))

        assertTrue(grid.isOnGrid(PositionGrid.Position(0, 0)))
        assertTrue(grid.isOnGrid(PositionGrid.Position(4, 8)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(-1, 0)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(5, 0)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(0, 9)))
    }
}
