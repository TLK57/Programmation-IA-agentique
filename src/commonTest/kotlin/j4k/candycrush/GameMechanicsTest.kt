package j4k.candycrush

import j4k.candycrush.GameMechanics.InsertMove
import j4k.candycrush.GameMechanics.Move
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameMechanicsTest {

    private fun mechanics(text: String) = GameMechanics(GameField.fromString(text))

    // --- Échange et validité ---

    @Test
    fun swapTilesExchangesContent() {
        val m = mechanics("[A, B]\n[C, D]")
        m.swapTiles(pos(0, 0), pos(1, 0))
        assertEquals("[B, A]\n[C, D]", m.toString())
    }

    @Test
    fun swapFormingHorizontalLineIsAllowed() {
        val m = mechanics("[A, A, B, A]\n[C, D, E, C]")
        assertTrue(m.isSwapAllowed(pos(2, 0), pos(3, 0)))
    }

    @Test
    fun swapFormingVerticalLineIsAllowed() {
        val m = mechanics("[A, C]\n[A, D]\n[B, A]")
        assertTrue(m.isSwapAllowed(pos(0, 2), pos(1, 2)))
    }

    @Test
    fun swapAllowedWhenOnlyTheOtherTileAligns() {
        val m = mechanics("[B, A, C]\n[B, D, E]\n[A, B, C]")
        assertTrue(m.isSwapAllowed(pos(0, 2), pos(1, 2)))
    }

    @Test
    fun swapWithoutAlignmentIsRefused() {
        val m = mechanics("[A, B, C]\n[D, E, A]")
        assertFalse(m.isSwapAllowed(pos(0, 0), pos(1, 0)))
    }

    @Test
    fun swapWithHoleIsRefused() {
        val m = mechanics("[A, A, H, A]")
        assertFalse(m.isSwapAllowed(pos(2, 0), pos(3, 0)))
    }

    @Test
    fun swapOutsideTheGridIsRefused() {
        val m = mechanics("[A, A, B]")
        assertFalse(m.isSwapAllowed(pos(2, 0), pos(3, 0)))
    }

    @Test
    fun diagonalOrDistantSwapIsRefused() {
        val diagonal = mechanics("[A, A, B]\n[C, A, D]")
        assertFalse(diagonal.isSwapAllowed(pos(1, 1), pos(2, 0)))
        val distant = mechanics("[A, A, B, C, A]")
        assertFalse(distant.isSwapAllowed(pos(2, 0), pos(4, 0)))
    }

    @Test
    fun isSwapAllowedDoesNotChangeTheField() {
        val m = mechanics("[A, A, B, A]\n[C, D, E, C]")
        val before = m.toString()
        m.isSwapAllowed(pos(2, 0), pos(3, 0))
        m.isSwapAllowed(pos(0, 0), pos(0, 1))
        assertEquals(before, m.toString())
    }

    @Test
    fun removeTilePutsAHole() {
        val m = mechanics("[A, B]")
        m.removeTile(pos(1, 0))
        assertEquals("[A, H]", m.toString())
    }

    // --- Détection des alignements ---

    @Test
    fun horizontalSurroundingsAreSortedLeftToRight() {
        val m = mechanics("[B, A, A, A, C]")
        val expected = (1..3).map { TileCell(Tile.A, pos(it, 0)) }
        assertEquals(expected, m.getHorizontalSurroundings(pos(2, 0)))
        assertEquals(expected, m.getHorizontalSurroundings(pos(3, 0)))
    }

    @Test
    fun verticalSurroundingsAreSortedTopToBottom() {
        val m = mechanics("[C]\n[D]\n[D]\n[B]")
        assertEquals(listOf(TileCell(Tile.D, pos(0, 1)), TileCell(Tile.D, pos(0, 2))), m.getVerticalSurroundings(pos(0, 2)))
    }

    @Test
    fun surroundingsOfSixAreNotLimited() {
        val m = mechanics("[E, E, E, E, E, E]")
        assertEquals(6, m.getHorizontalSurroundings(pos(0, 0)).size)
        assertTrue(m.isInRowWithThree(pos(5, 0)))
    }

    @Test
    fun surroundingsOfHoleContainOnlyTheHole() {
        val m = mechanics("[H, H, H]")
        assertEquals(listOf(TileCell(Tile.Hole, pos(1, 0))), m.getHorizontalSurroundings(pos(1, 0)))
        assertEquals(listOf(TileCell(Tile.Hole, pos(1, 0))), m.getVerticalSurroundings(pos(1, 0)))
    }

    @Test
    fun holesAreNeverAligned() {
        val m = mechanics("[H, H, H]\n[H, A, B]\n[H, C, D]")
        assertFalse(m.isInRowWithThree(pos(0, 0)))
        assertTrue(m.getConnectedTiles(pos(0, 0)).isEmpty())
    }

    @Test
    fun twoInARowIsNotAnAlignment() {
        val m = mechanics("[A, A, B]")
        assertFalse(m.isInRowWithThree(pos(0, 0)))
        assertTrue(m.getConnectedTiles(pos(0, 0)).isEmpty())
    }

    @Test
    fun alignmentOfFourIsDetected() {
        val m = mechanics("[C, C, C, C, A]")
        assertEquals(4, m.getConnectedTiles(pos(1, 0)).size)
        assertFalse(m.isInRowWithThree(pos(4, 0)))
    }

    @Test
    fun verticalAlignmentIsDetected() {
        val m = mechanics("[B, A]\n[B, C]\n[B, A]")
        assertTrue(m.isInRowWithThree(pos(0, 1)))
        assertEquals((0..2).map { TileCell(Tile.B, pos(0, it)) }, m.getConnectedTiles(pos(0, 0)))
    }

    @Test
    fun crossingGivesVerticalThenHorizontalWithCenterTwice() {
        val m = mechanics("[B, A, C]\n[A, A, A]\n[D, A, E]")
        val connected = m.getConnectedTiles(pos(1, 1))
        val vertical = (0..2).map { TileCell(Tile.A, pos(1, it)) }
        val horizontal = (0..2).map { TileCell(Tile.A, pos(it, 1)) }
        assertEquals(vertical + horizontal, connected)
        assertEquals(2, connected.count { it.position == pos(1, 1) })
    }

    @Test
    fun findAllAlignedPositionsCoversWholeGrid() {
        val m = mechanics("[A, A, A]\n[B, C, D]\n[E, C, D]\n[B, C, A]")
        assertEquals(setOf(pos(0, 0), pos(1, 0), pos(2, 0), pos(1, 1), pos(1, 2), pos(1, 3)), m.findAllAlignedPositions())
    }

    // --- Chute ---

    @Test
    fun nextDropMoveTakesFirstTileAboveLowestHole() {
        val m = mechanics("[A]\n[H]\n[B]\n[H]\n[C]")
        assertEquals(Move(target = pos(0, 3), tile = pos(0, 2)), m.getNextDropMove(0))
    }

    @Test
    fun noDropMoveWhenNothingToFall() {
        assertNull(mechanics("[H]\n[H]\n[A]\n[B]").getNextDropMove(0))
        assertNull(mechanics("[A]\n[B]").getNextDropMove(0))
    }

    @Test
    fun moveMovesTileAndLeavesHole() {
        val m = mechanics("[A]\n[H]")
        m.move(Move(target = pos(0, 1), tile = pos(0, 0)))
        assertEquals("[H]\n[A]", m.toString())
    }

    @Test
    fun dropToGroundKeepsOrderAndPutsHolesOnTop() {
        val m = mechanics("[A]\n[H]\n[B]\n[H]\n[C]\n[H]")
        val moves = m.dropToGround(0)
        assertEquals("[H]\n[H]\n[H]\n[A]\n[B]\n[C]", m.toString())
        assertEquals(
            listOf(
                Move(pos(0, 5), pos(0, 4)),
                Move(pos(0, 4), pos(0, 2)),
                Move(pos(0, 3), pos(0, 0)),
            ),
            moves,
        )
    }

    @Test
    fun dropAllToGroundProcessesColumnsLeftToRight() {
        val m = mechanics("[A, B]\n[H, H]")
        val moves = m.dropAllToGround()
        assertEquals("[H, H]\n[A, B]", m.toString())
        assertEquals(listOf(Move(pos(0, 1), pos(0, 0)), Move(pos(1, 1), pos(1, 0))), moves)
    }

    // --- Remplissage ---

    @Test
    fun listEmptyCellsFindsAllHoles() {
        val m = mechanics("[H, A]\n[B, H]")
        assertEquals(setOf(pos(0, 0), pos(1, 1)), m.listEmptyCells().toSet())
        assertEquals(2, m.listEmptyCells().size)
    }

    @Test
    fun newTileMovesAreSortedBottomRowFirstAndAskTheStoreInThatOrder() {
        val m = mechanics("[H, H]\n[H, A]")
        val askedColumns = mutableListOf<Int>()
        val tiles = sequenceOf(Tile.C, Tile.D, Tile.E)
        val moves = m.getNewTileMoves { column -> askedColumns += column; tiles() }
        assertEquals(
            listOf(InsertMove(pos(0, 1), Tile.C), InsertMove(pos(0, 0), Tile.D), InsertMove(pos(1, 0), Tile.E)),
            moves,
        )
        assertEquals(listOf(0, 0, 1), askedColumns)
        assertEquals("[H, H]\n[H, A]", m.toString())
    }

    @Test
    fun insertPlacesTiles() {
        val m = mechanics("[H, H]\n[H, A]")
        m.insert(m.getNewTileMoves { Tile.B })
        assertEquals("[B, B]\n[B, A]", m.toString())
    }

    @Test
    fun insertMovesSortFromLowestRowToHighest() {
        val unsorted = listOf(InsertMove(pos(0, 0), Tile.A), InsertMove(pos(1, 3), Tile.B), InsertMove(pos(0, 2), Tile.C))
        assertEquals(listOf(3, 2, 0), unsorted.sorted().map { it.target.row })
    }

    @Test
    fun toStringIsFieldNotation() {
        assertEquals("[A, H]", mechanics("[A,H]").toString())
    }
}
