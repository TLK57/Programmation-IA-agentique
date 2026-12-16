package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameMechanicsAlignmentTest {

    private fun mechanics(text: String) = GameMechanics(GameField.fromString(text))

    private fun cells(tile: Tile, vararg positions: Pair<Int, Int>): List<TileCell> =
        positions.map { (column, row) -> TileCell(tile, Position(column, row)) }

    // --- toString, swapTiles, removeTile ---

    @Test
    fun toStringIsFieldToString() {
        val text = "[A, B]\n[C, H]"
        assertEquals(text, mechanics(text).toString())
    }

    @Test
    fun swapTilesExchangesContent() {
        val m = mechanics("[A, B, C]\n[D, E, H]")
        m.swapTiles(Position(0, 0), Position(1, 0))
        assertEquals("[B, A, C]\n[D, E, H]", m.toString())
        m.swapTiles(Position(2, 0), Position(2, 1))
        assertEquals("[B, A, H]\n[D, E, C]", m.toString())
    }

    @Test
    fun swapTilesWorksOnTheGivenFieldWithoutCopy() {
        val field = GameField.fromString("[A, B]")
        GameMechanics(field).swapTiles(Position(0, 0), Position(1, 0))
        assertEquals("[B, A]", field.toString())
    }

    @Test
    fun swapTilesOutsideFieldHasNoEffect() {
        val m = mechanics("[A, B]")
        m.swapTiles(Position(0, 0), Position(-1, 0))
        m.swapTiles(Position(1, 0), Position(1, 1))
        assertEquals("[A, B]", m.toString())
    }

    @Test
    fun removeTilePutsHole() {
        val m = mechanics("[A, B]\n[C, D]")
        m.removeTile(Position(1, 1))
        assertEquals("[A, B]\n[C, H]", m.toString())
    }

    // --- Suites horizontales et verticales ---

    @Test
    fun horizontalSurroundingsOfThree() {
        val m = mechanics("[B, A, A, A, C]")
        val expected = cells(Tile.A, 1 to 0, 2 to 0, 3 to 0)
        assertEquals(expected, m.getHorizontalSurroundings(Position(1, 0)))
        assertEquals(expected, m.getHorizontalSurroundings(Position(2, 0)))
        assertEquals(expected, m.getHorizontalSurroundings(Position(3, 0)))
    }

    @Test
    fun horizontalSurroundingsOfSix() {
        val m = mechanics("[C, C, C, C, C, C]")
        val expected = cells(Tile.C, 0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0)
        assertEquals(expected, m.getHorizontalSurroundings(Position(3, 0)))
    }

    @Test
    fun horizontalSurroundingsOfLoneTile() {
        val m = mechanics("[A, B, A]")
        assertEquals(cells(Tile.B, 1 to 0), m.getHorizontalSurroundings(Position(1, 0)))
    }

    @Test
    fun horizontalSurroundingsStopsAtDifferentTile() {
        val m = mechanics("[A, A, B, A, A]")
        assertEquals(cells(Tile.A, 3 to 0, 4 to 0), m.getHorizontalSurroundings(Position(4, 0)))
    }

    @Test
    fun verticalSurroundingsOfThree() {
        val m = mechanics("[A]\n[D]\n[D]\n[D]\n[B]")
        val expected = cells(Tile.D, 0 to 1, 0 to 2, 0 to 3)
        assertEquals(expected, m.getVerticalSurroundings(Position(0, 3)))
    }

    @Test
    fun verticalSurroundingsOfSix() {
        val m = mechanics("[E]\n[E]\n[E]\n[E]\n[E]\n[E]\n[A]")
        val expected = cells(Tile.E, 0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4, 0 to 5)
        assertEquals(expected, m.getVerticalSurroundings(Position(0, 0)))
    }

    @Test
    fun surroundingsOfHoleIsOnlyTheHole() {
        val m = mechanics("[H, H, H]\n[H, H, H]\n[H, H, H]")
        val expected = listOf(TileCell(Tile.Hole, Position(1, 1)))
        assertEquals(expected, m.getHorizontalSurroundings(Position(1, 1)))
        assertEquals(expected, m.getVerticalSurroundings(Position(1, 1)))
    }

    @Test
    fun surroundingsOutsideFieldIsOnlyThatCell() {
        val m = mechanics("[A, A, A]")
        val expected = listOf(TileCell(Tile.OutOfSpace, Position(3, 0)))
        assertEquals(expected, m.getHorizontalSurroundings(Position(3, 0)))
    }

    @Test
    fun holeBreaksSequence() {
        val m = mechanics("[A, A, H, A, A]")
        assertEquals(cells(Tile.A, 0 to 0, 1 to 0), m.getHorizontalSurroundings(Position(0, 0)))
    }

    // --- isInRowWithThree ---

    @Test
    fun threeInRowHorizontal() {
        val m = mechanics("[A, A, A, B]")
        assertTrue(m.isInRowWithThree(Position(0, 0)))
        assertTrue(m.isInRowWithThree(Position(2, 0)))
        assertFalse(m.isInRowWithThree(Position(3, 0)))
    }

    @Test
    fun threeInRowVertical() {
        val m = mechanics("[B]\n[C]\n[C]\n[C]")
        assertTrue(m.isInRowWithThree(Position(0, 1)))
        assertFalse(m.isInRowWithThree(Position(0, 0)))
    }

    @Test
    fun twoInRowIsNotAnAlignment() {
        val m = mechanics("[A, A, B]\n[A, C, B]\n[D, C, E]")
        (0..2).forEach { column ->
            (0..2).forEach { row -> assertFalse(m.isInRowWithThree(Position(column, row))) }
        }
    }

    @Test
    fun sixInRowIsAnAlignment() {
        val m = mechanics("[B, B, B, B, B, B]")
        (0..5).forEach { assertTrue(m.isInRowWithThree(Position(it, 0))) }
    }

    @Test
    fun holesAreNeverAligned() {
        val m = mechanics("[H, H, H]\n[H, A, H]\n[H, H, H]")
        assertFalse(m.isInRowWithThree(Position(0, 0)))
        assertFalse(m.isInRowWithThree(Position(1, 0)))
        assertFalse(m.isInRowWithThree(Position(1, 1)))
    }

    @Test
    fun outOfSpaceIsNeverAligned() {
        assertFalse(mechanics("[A, A, A]").isInRowWithThree(Position(-1, 0)))
    }

    // --- getConnectedTiles ---

    @Test
    fun connectedTilesHorizontalOnly() {
        val m = mechanics("[A, A, A]\n[B, C, D]")
        assertEquals(cells(Tile.A, 0 to 0, 1 to 0, 2 to 0), m.getConnectedTiles(Position(1, 0)))
    }

    @Test
    fun connectedTilesVerticalOnly() {
        val m = mechanics("[A, B]\n[A, C]\n[A, D]")
        assertEquals(cells(Tile.A, 0 to 0, 0 to 1, 0 to 2), m.getConnectedTiles(Position(0, 2)))
    }

    @Test
    fun connectedTilesCrossingListsVerticalThenHorizontalWithCenterTwice() {
        val m = mechanics(
            """
            [B, C, B]
            [C, C, C]
            [B, C, B]
            """,
        )
        val expected = cells(Tile.C, 1 to 0, 1 to 1, 1 to 2) + cells(Tile.C, 0 to 1, 1 to 1, 2 to 1)
        assertEquals(expected, m.getConnectedTiles(Position(1, 1)))
    }

    @Test
    fun connectedTilesLShape() {
        val m = mechanics(
            """
            [D, A, B]
            [D, B, A]
            [D, D, D]
            """,
        )
        val expected = cells(Tile.D, 0 to 0, 0 to 1, 0 to 2) + cells(Tile.D, 0 to 2, 1 to 2, 2 to 2)
        assertEquals(expected, m.getConnectedTiles(Position(0, 2)))
    }

    @Test
    fun connectedTilesOfSix() {
        val m = mechanics("[E, E, E, E, E, E]")
        assertEquals(6, m.getConnectedTiles(Position(0, 0)).size)
    }

    @Test
    fun connectedTilesEmptyWithoutAlignment() {
        val m = mechanics("[A, A, B]\n[C, D, B]")
        assertTrue(m.getConnectedTiles(Position(0, 0)).isEmpty())
    }

    @Test
    fun connectedTilesEmptyForHole() {
        val m = mechanics("[H, H, H]\n[H, H, H]\n[H, H, H]")
        assertTrue(m.getConnectedTiles(Position(1, 1)).isEmpty())
    }

    // --- isSwapAllowed ---

    @Test
    fun swapAllowedWhenItCreatesHorizontalAlignment() {
        val m = mechanics("[A, A, B]\n[C, D, A]")
        assertTrue(m.isSwapAllowed(Position(2, 0), Position(2, 1)))
    }

    @Test
    fun swapAllowedWhenItCreatesVerticalAlignment() {
        val m = mechanics("[A, B]\n[A, C]\n[B, A]")
        assertTrue(m.isSwapAllowed(Position(0, 2), Position(1, 2)))
    }

    @Test
    fun swapAllowedWhenOnlyTheOtherTileAligns() {
        // La case (0,0) reçoit C sans alignement, mais A arrive en (1,0) et complète [A, A, A] vertical.
        val m = mechanics("[A, C]\n[B, A]\n[D, A]")
        assertTrue(m.isSwapAllowed(Position(0, 0), Position(1, 0)))
    }

    @Test
    fun swapRefusedWithoutAlignment() {
        val m = mechanics("[A, B, C]\n[D, E, A]")
        assertFalse(m.isSwapAllowed(Position(0, 0), Position(1, 0)))
    }

    @Test
    fun swapRefusedWithHole() {
        // Échanger le trou avec le A du dessous alignerait trois A, mais un trou ne peut pas être échangé.
        val m = mechanics("[A, A, H]\n[C, D, A]")
        assertFalse(m.isSwapAllowed(Position(2, 0), Position(2, 1)))
    }

    @Test
    fun swapRefusedOutsideField() {
        val m = mechanics("[A, A, B]")
        assertFalse(m.isSwapAllowed(Position(2, 0), Position(3, 0)))
    }

    @Test
    fun isSwapAllowedLeavesFieldUnchanged() {
        val text = "[A, A, B]\n[C, D, A]"
        val m = mechanics(text)
        m.isSwapAllowed(Position(2, 0), Position(2, 1))
        assertEquals(text, m.toString())
        m.isSwapAllowed(Position(0, 0), Position(1, 1))
        assertEquals(text, m.toString())
    }
}
