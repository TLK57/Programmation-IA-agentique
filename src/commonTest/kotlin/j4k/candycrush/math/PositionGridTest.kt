package j4k.candycrush.math

import com.soywiz.korma.geom.Point
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PositionGridTest {

    @Test
    fun valeursParDefautDePositionEtPositionGrid() {
        val defaultPos = PositionGrid.Position()
        assertEquals(0, defaultPos.column)
        assertEquals(0, defaultPos.row)

        val grid = PositionGrid(columns = 5, rows = 9, tileSize = 100)
        assertEquals(0, grid.x)
        assertEquals(0, grid.y)
        assertEquals(5, grid.columns)
        assertEquals(9, grid.rows)
        assertEquals(100, grid.tileSize)
    }

    @Test
    fun getPositionCalculeLeCoinHautGaucheEnPixels() {
        val grid = PositionGrid(x = 30, y = 250, columns = 5, rows = 9, tileSize = 150)

        assertEquals(Point(30, 250), grid.getPosition(column = 0, row = 0))
        assertEquals(Point(330, 700), grid.getPosition(column = 2, row = 3))
        assertEquals(Point(-120, 100), grid.getPosition(column = -1, row = -1))
    }

    @Test
    fun getFieldConvertitUnPixelEnCase() {
        val grid = PositionGrid(x = 30, y = 250, columns = 5, rows = 9, tileSize = 150)

        assertEquals(PositionGrid.Position(0, 0), grid.getField(posX = 30, posY = 250))
        assertEquals(PositionGrid.Position(0, 0), grid.getField(posX = 179, posY = 399))
        assertEquals(PositionGrid.Position(1, 0), grid.getField(posX = 180, posY = 250))
        assertEquals(PositionGrid.Position(2, 3), grid.getField(posX = 400, posY = 750))
        assertEquals(PositionGrid.Position(-1, -1), grid.getField(posX = 29, posY = 249))
    }

    @Test
    fun isOnGridVerifieLesBornes() {
        val grid = PositionGrid(x = 10, y = 20, columns = 5, rows = 9, tileSize = 100)

        assertTrue(grid.isOnGrid(PositionGrid.Position(0, 0)))
        assertTrue(grid.isOnGrid(PositionGrid.Position(4, 8)))

        assertFalse(grid.isOnGrid(PositionGrid.Position(-1, 0)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(0, -1)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(5, 0)))
        assertFalse(grid.isOnGrid(PositionGrid.Position(0, 9)))
    }
}
