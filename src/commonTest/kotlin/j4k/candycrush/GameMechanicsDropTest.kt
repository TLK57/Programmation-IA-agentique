package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameMechanicsDropTest {

    private fun mechanics(text: String) = GameMechanics(GameField.fromString(text))

    /** Source de bonbons déterministe : renvoie les bonbons donnés, dans l'ordre, et note les colonnes demandées. */
    private class ScriptedStore(vararg tiles: Tile) : (Int) -> Tile {
        private val remaining = tiles.toMutableList()
        val requestedColumns = mutableListOf<Int>()
        override fun invoke(column: Int): Tile {
            requestedColumns += column
            return remaining.removeAt(0)
        }
    }

    // --- getNextDropMove ---

    @Test
    fun nextDropMoveFindsLowestHoleAndTileAbove() {
        val m = mechanics("[A]\n[B]\n[H]\n[C]")
        assertEquals(Move(target = Position(0, 2), tile = Position(0, 1)), m.getNextDropMove(0))
    }

    @Test
    fun nextDropMoveSkipsHolesAboveTheLowestHole() {
        val m = mechanics("[A]\n[H]\n[H]\n[C]")
        assertEquals(Move(target = Position(0, 2), tile = Position(0, 0)), m.getNextDropMove(0))
    }

    @Test
    fun nextDropMoveNullWhenColumnIsFull() {
        assertNull(mechanics("[A]\n[B]").getNextDropMove(0))
    }

    @Test
    fun nextDropMoveNullWhenHolesAreOnTop() {
        assertNull(mechanics("[H]\n[H]\n[A]").getNextDropMove(0))
    }

    @Test
    fun nextDropMoveNullWhenColumnIsOnlyHoles() {
        assertNull(mechanics("[H]\n[H]").getNextDropMove(0))
    }

    @Test
    fun nextDropMoveNullOutsideField() {
        assertNull(mechanics("[A]\n[H]").getNextDropMove(3))
    }

    @Test
    fun nextDropMoveDoesNotChangeField() {
        val m = mechanics("[A]\n[H]")
        m.getNextDropMove(0)
        assertEquals("[A]\n[H]", m.toString())
    }

    // --- move ---

    @Test
    fun moveCopiesTileToTargetAndLeavesHole() {
        val m = mechanics("[A, B]\n[H, C]")
        m.move(Move(target = Position(0, 1), tile = Position(0, 0)))
        assertEquals("[H, B]\n[A, C]", m.toString())
    }

    // --- dropToGround ---

    @Test
    fun dropToGroundReturnsMovesInOrder() {
        val m = mechanics("[A]\n[H]\n[B]\n[H]")
        val moves = m.dropToGround(0)
        assertEquals(
            listOf(
                Move(target = Position(0, 3), tile = Position(0, 2)),
                Move(target = Position(0, 2), tile = Position(0, 0)),
            ),
            moves,
        )
        assertEquals("[H]\n[H]\n[A]\n[B]", m.toString())
    }

    @Test
    fun dropToGroundKeepsVerticalOrder() {
        val m = mechanics("[A]\n[B]\n[C]\n[H]\n[H]")
        val moves = m.dropToGround(0)
        assertEquals(
            listOf(
                Move(target = Position(0, 4), tile = Position(0, 2)),
                Move(target = Position(0, 3), tile = Position(0, 1)),
                Move(target = Position(0, 2), tile = Position(0, 0)),
            ),
            moves,
        )
        assertEquals("[H]\n[H]\n[A]\n[B]\n[C]", m.toString())
    }

    @Test
    fun dropToGroundOnlyAffectsItsColumn() {
        val m = mechanics("[A, D]\n[H, H]")
        m.dropToGround(0)
        assertEquals("[H, D]\n[A, H]", m.toString())
    }

    @Test
    fun dropToGroundWithNothingToDo() {
        val m = mechanics("[H]\n[A]")
        assertTrue(m.dropToGround(0).isEmpty())
        assertEquals("[H]\n[A]", m.toString())
    }

    @Test
    fun dropAllToGroundProcessesColumnsLeftToRight() {
        val m = mechanics(
            """
            [A, B, C]
            [H, D, H]
            [E, H, H]
            """,
        )
        val moves = m.dropAllToGround()
        assertEquals(
            listOf(
                Move(target = Position(0, 1), tile = Position(0, 0)),
                Move(target = Position(1, 2), tile = Position(1, 1)),
                Move(target = Position(1, 1), tile = Position(1, 0)),
                Move(target = Position(2, 2), tile = Position(2, 0)),
            ),
            moves,
        )
        assertEquals("[H, H, H]\n[A, B, H]\n[E, D, C]", m.toString())
    }

    @Test
    fun afterDropAllHolesAreAboveAllTiles() {
        val m = mechanics(
            """
            [A, H, C, H]
            [H, B, H, D]
            [C, H, A, H]
            [H, E, H, B]
            """,
        )
        m.dropAllToGround()
        (0 until 4).forEach { column ->
            val tiles = m.field.getColumn(column)
            val firstTile = tiles.indexOfFirst { it.isTile() }
            assertTrue(tiles.drop(firstTile).all { it.isTile() }, "colonne $column : $tiles")
        }
    }

    // --- listEmptyCells ---

    @Test
    fun listEmptyCellsFindsAllHoles() {
        val m = mechanics("[H, A, H]\n[B, H, C]")
        assertEquals(listOf(Position(0, 0), Position(2, 0), Position(1, 1)), m.listEmptyCells())
    }

    @Test
    fun listEmptyCellsEmptyOnFullField() {
        assertTrue(mechanics("[A, B]\n[C, D]").listEmptyCells().isEmpty())
    }

    // --- getNewTileMoves, insert ---

    @Test
    fun newTileMovesFromBottomRowToTop() {
        val m = mechanics(
            """
            [H, H]
            [H, A]
            [B, C]
            """,
        )
        val store = ScriptedStore(Tile.D, Tile.E, Tile.A)
        val moves = m.getNewTileMoves(store)
        assertEquals(
            listOf(
                InsertMove(Position(0, 1), Tile.D),
                InsertMove(Position(0, 0), Tile.E),
                InsertMove(Position(1, 0), Tile.A),
            ),
            moves,
        )
        assertEquals(listOf(0, 0, 1), store.requestedColumns)
    }

    @Test
    fun newTileMovesDoNotChangeField() {
        val m = mechanics("[H, A]")
        m.getNewTileMoves { Tile.B }
        assertEquals("[H, A]", m.toString())
    }

    @Test
    fun newTileMovesEmptyWhenNoHole() {
        assertTrue(mechanics("[A, B]").getNewTileMoves { Tile.C }.isEmpty())
    }

    @Test
    fun insertPlacesTiles() {
        val m = mechanics("[H, H]\n[H, A]")
        m.insert(listOf(InsertMove(Position(0, 1), Tile.B), InsertMove(Position(0, 0), Tile.C), InsertMove(Position(1, 0), Tile.D)))
        assertEquals("[C, D]\n[B, A]", m.toString())
    }

    @Test
    fun dropThenFillGivesFullField() {
        val m = mechanics("[A, H]\n[H, B]\n[C, H]")
        m.dropAllToGround()
        m.insert(m.getNewTileMoves { Tile.E })
        assertEquals("[E, E]\n[A, E]\n[C, B]", m.toString())
    }

    @Test
    fun insertMoveNaturalOrderIsBottomRowFirst() {
        val unsorted = listOf(
            InsertMove(Position(1, 0), Tile.A),
            InsertMove(Position(0, 2), Tile.B),
            InsertMove(Position(2, 1), Tile.C),
            InsertMove(Position(0, 0), Tile.D),
        )
        assertEquals(listOf(2, 1, 0, 0), unsorted.sorted().map { it.target.row })
        assertEquals(InsertMove(Position(0, 0), Tile.D), unsorted.sorted()[2])
    }

    @Test
    fun nestedAndShortNamesAreTheSameClasses() {
        val nested: GameMechanics.Move = Move(Position(0, 1), Position(0, 0))
        val insert: GameMechanics.InsertMove = InsertMove(Position(0, 0), Tile.A)
        assertEquals(Position(0, 1), nested.target)
        assertEquals(Tile.A, insert.tile)
    }
}
