package j4k.candycrush.model

import j4k.candycrush.pos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class GameFieldTest {

    @Test
    fun newFieldIsFullOfHoles() {
        val field = GameField(2, 2)
        assertEquals("[H, H]\n[H, H]", field.toString())
    }

    @Test
    fun fromStringAcceptsSpacesIndentationAndBlankLines() {
        val field = GameField.fromString(
            """

                [A,B, C]
                  [D, E ,H]

            """,
        )
        assertEquals(3, field.columnsSize)
        assertEquals(2, field.rowSize)
        assertEquals("[A, B, C]\n[D, E, H]", field.toString())
    }

    @Test
    fun toStringAndFromStringAreInverse() {
        val text = "[A, H]\n[H, B]"
        assertEquals(text, GameField.fromString(text).toString())
    }

    @Test
    fun accessByColumnThenRowAndByRowThenColumn() {
        val field = GameField.fromString("[A, B, C]\n[D, E, H]")
        assertEquals(Tile.B, field[1, 0])
        assertEquals(Tile.E, field[pos(1, 1)])
        assertEquals(Tile.D, field[1][0])
        assertEquals(Row(Tile.D, Tile.E, Tile.Hole), field.getRow(1))
    }

    @Test
    fun readingOutsideTheFieldGivesOutOfSpace() {
        val field = GameField.fromString("[A, B]\n[C, D]")
        assertEquals(Tile.OutOfSpace, field[-1, 0])
        assertEquals(Tile.OutOfSpace, field[2, 0])
        assertEquals(Tile.OutOfSpace, field[0, 2])
        assertEquals(Tile.OutOfSpace, field[pos(0, -1)])
        assertEquals(Row.outOfSpace(), field[5])
        assertEquals(Tile.OutOfSpace, field[5][0])
    }

    @Test
    fun rowsReturnedByGetAreLiveViews() {
        val field = GameField(3, 2)
        field[1][2] = "B"
        assertEquals(Tile.B, field[2, 1])
    }

    @Test
    fun setByPositionAndByCoordinates() {
        val field = GameField(2, 2)
        field[pos(1, 0)] = Tile.C
        field[0, 1] = Tile.D
        assertEquals("[H, C]\n[D, H]", field.toString())
    }

    @Test
    fun getColumnReadsTopToBottom() {
        val field = GameField.fromString("[A, B]\n[C, D]\n[E, H]")
        assertEquals(listOf(Tile.B, Tile.D, Tile.Hole), field.getColumn(1))
    }

    @Test
    fun getColumnOutsideTheFieldFails() {
        val field = GameField(2, 2)
        assertFailsWith<IllegalArgumentException> { field.getColumn(2) }
        assertFailsWith<IllegalArgumentException> { field.getColumn(-1) }
    }

    @Test
    fun getTileCellGivesTileAndPosition() {
        val field = GameField.fromString("[A, B]\n[C, D]")
        assertEquals(TileCell(Tile.C, pos(0, 1)), field.getTileCell(column = 0, row = 1))
        assertEquals(TileCell(Tile.A, pos(0, 0)), field.getTileCell())
        assertEquals(TileCell(Tile.D, pos(1, 1)), field.getTileCell(pos(1, 1)))
    }

    @Test
    fun cloneIsIndependent() {
        val field = GameField.fromString("[A, B]\n[C, D]")
        val copy = field.clone()
        copy[0, 0] = Tile.E
        assertEquals(Tile.A, field[0, 0])
        assertEquals(Tile.E, copy[0, 0])
        assertNotEquals(field, copy)
    }
}
