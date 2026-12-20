package j4k.candycrush.math

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class PositionGridTest {
    @Test fun mapsPositionsAndBounds() {
        val grid = PositionGrid(10, 20, 5, 9, 30)
        assertEquals(70.0, grid.getPosition(2, 1).x)
        assertEquals(50.0, grid.getPosition(2, 1).y)
        assertEquals(PositionGrid.Position(2, 1), grid.getField(70, 50))
        assertTrue(grid.isOnGrid(PositionGrid.Position(4, 8)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(5, 0)))
    }
}
