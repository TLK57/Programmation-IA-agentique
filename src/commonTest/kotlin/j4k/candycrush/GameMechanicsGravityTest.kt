package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GameMechanicsGravityTest {
    @Test
    fun findsAndAppliesDropMovesFromBottomToTop() {
        val field = GameField.fromString("[A, B]\n[B, H]\n[H, H]\n[H, C]")
        val mechanics = GameMechanics(field)

        assertEquals(
            GameMechanics.Move(Position(0, 3), Position(0, 1)),
            mechanics.getNextDropMove(0)
        )
        val moves = mechanics.dropToGround(0)
        assertEquals(
            listOf(
                GameMechanics.Move(Position(0, 3), Position(0, 1)),
                GameMechanics.Move(Position(0, 2), Position(0, 0))
            ),
            moves
        )
        assertEquals(listOf(Tile.Hole, Tile.Hole, Tile.A, Tile.B), field.getColumn(0))
        assertNull(mechanics.getNextDropMove(0))
    }

    @Test
    fun dropsAllColumnsFromLeftToRightAndPreservesCandyOrder() {
        val field = GameField.fromString("[A, B]\n[H, C]\n[H, H]")
        val mechanics = GameMechanics(field)

        assertEquals(
            listOf(
                GameMechanics.Move(Position(0, 2), Position(0, 0)),
                GameMechanics.Move(Position(1, 2), Position(1, 1)),
                GameMechanics.Move(Position(1, 1), Position(1, 0))
            ),
            mechanics.dropAllToGround()
        )
        assertEquals(listOf(Tile.Hole, Tile.Hole, Tile.A), field.getColumn(0))
        assertEquals(listOf(Tile.Hole, Tile.B, Tile.C), field.getColumn(1))
    }

    @Test
    fun listsHolesAndGeneratesBottomUpInsertionsWithoutChangingGrid() {
        val field = GameField.fromString("[H, A, H]\n[B, H, H]\n[H, C, H]")
        val mechanics = GameMechanics(field)
        val requestedColumns = mutableListOf<Int>()
        val before = field.toString()

        assertEquals(
            listOf(
                Position(0, 0), Position(2, 0), Position(1, 1),
                Position(2, 1), Position(0, 2), Position(2, 2)
            ),
            mechanics.listEmptyCells()
        )
        val insertions = mechanics.getNewTileMoves { column ->
            requestedColumns.add(column)
            Tile.values()[(requestedColumns.size - 1) % 5]
        }

        assertEquals(listOf(0, 2, 1, 2, 0, 2), requestedColumns)
        assertEquals(
            listOf(
                GameMechanics.InsertMove(Position(0, 2), Tile.A),
                GameMechanics.InsertMove(Position(2, 2), Tile.B),
                GameMechanics.InsertMove(Position(1, 1), Tile.C),
                GameMechanics.InsertMove(Position(2, 1), Tile.D),
                GameMechanics.InsertMove(Position(0, 0), Tile.E),
                GameMechanics.InsertMove(Position(2, 0), Tile.A)
            ),
            insertions
        )
        assertEquals(before, field.toString())
        assertEquals(insertions.sorted(), insertions)
    }

    @Test
    fun insertsAllPreparedTilesAtTheirTargets() {
        val field = GameField.fromString("[H, A]\n[H, H]")
        val mechanics = GameMechanics(field)
        val insertions = listOf(
            GameMechanics.InsertMove(Position(0, 1), Tile.C),
            GameMechanics.InsertMove(Position(0, 0), Tile.D),
            GameMechanics.InsertMove(Position(1, 1), Tile.E)
        )

        mechanics.insert(insertions)

        assertEquals("[D, A]\n[C, E]", field.toString())
    }
}
