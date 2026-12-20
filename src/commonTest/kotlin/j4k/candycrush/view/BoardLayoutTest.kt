package j4k.candycrush.view

import j4k.candycrush.model.Level2
import j4k.candycrush.model.StandardLevel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests unitaires pour [BoardLayout] vérifiant l'adaptation de la grille selon ses dimensions.
 */
class BoardLayoutTest {

    @Test
    fun testLevel1LayoutMatchesOriginalGeometry() {
        val layout = BoardLayout.forGrid(StandardLevel.COLUMNS, StandardLevel.ROWS)

        assertEquals(120, layout.tileSize)
        assertEquals(105, layout.gridX)
        assertEquals(250, layout.gridY)
        assertEquals(600, layout.gridWidth)
        assertEquals(1080, layout.gridHeight)
        assertEquals(70.0, layout.panelX)
        assertEquals(215.0, layout.panelY)
        assertEquals(670.0, layout.panelWidth)
        assertEquals(1150.0, layout.panelHeight)
        assertEquals(102.0, layout.candyDisplaySize)
    }

    @Test
    fun testLevel2LayoutAdaptsToSixByEightGrid() {
        val layout = BoardLayout.forGrid(Level2.COLUMNS, Level2.ROWS)

        assertEquals(120, layout.tileSize)
        assertEquals(45, layout.gridX)
        assertEquals(310, layout.gridY)
        assertEquals(720, layout.gridWidth)
        assertEquals(960, layout.gridHeight)
        assertEquals(10.0, layout.panelX)
        assertEquals(275.0, layout.panelY)
        assertEquals(790.0, layout.panelWidth)
        assertEquals(1030.0, layout.panelHeight)

        val grid = layout.toPositionGrid()
        assertEquals(6, grid.columns)
        assertEquals(8, grid.rows)
        assertEquals(120, grid.tileSize)
    }

    @Test
    fun testLargeGridScalesTileSizeToFitScreen() {
        val layout = BoardLayout.forGrid(columns = 9, rows = 12)

        assertEquals(80, layout.tileSize)
        assertTrue(layout.panelX >= 0.0)
        assertTrue(layout.panelX + layout.panelWidth <= BoardLayout.VIRTUAL_WIDTH)
        assertTrue(layout.panelY >= 0.0)
        assertTrue(layout.panelY + layout.panelHeight <= BoardLayout.VIRTUAL_HEIGHT)
    }
}
