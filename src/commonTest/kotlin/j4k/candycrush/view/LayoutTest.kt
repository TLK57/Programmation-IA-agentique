package j4k.candycrush.view

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LayoutTest {

    private fun assertFitsAndIsCentered(columns: Int, rows: Int) {
        val grid = Layout.positionGrid(columns, rows)
        assertEquals(columns, grid.columns)
        assertEquals(rows, grid.rows)
        assertEquals(Layout.GRID_TOP, grid.y)
        assertTrue(grid.tileSize * columns <= Layout.GRID_MAX_WIDTH)
        assertTrue(grid.tileSize * rows <= Layout.GRID_MAX_HEIGHT)
        val right = Layout.VIRTUAL_WIDTH - (grid.x + grid.tileSize * columns)
        assertTrue(kotlin.math.abs(grid.x - right) <= 1, "grille centrée horizontalement")
    }

    @Test
    fun firstLevelGridIsLimitedByHeight() {
        assertFitsAndIsCentered(5, 9)
        assertEquals(1090 / 9, Layout.positionGrid(5, 9).tileSize)
    }

    @Test
    fun secondLevelGridIsLimitedByWidth() {
        assertFitsAndIsCentered(6, 8)
        assertEquals(640 / 6, Layout.positionGrid(6, 8).tileSize)
    }
}
