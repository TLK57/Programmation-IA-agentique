package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid.Position
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GameFieldTest {

    private val text = "[A, B, C]\n[D, E, H]"

    @Test
    fun newFieldIsFullOfHoles() {
        val field = GameField(3, 2)
        assertEquals(3, field.columnsSize)
        assertEquals(2, field.rowSize)
        assertEquals("[H, H, H]\n[H, H, H]", field.toString())
    }

    @Test
    fun getByColumnThenRow() {
        val field = GameField.fromString(text)
        assertEquals(Tile.B, field[1, 0])
        assertEquals(Tile.D, field[0, 1])
        assertEquals(Tile.Hole, field[2, 1])
    }

    @Test
    fun getByPosition() {
        val field = GameField.fromString(text)
        assertEquals(Tile.E, field[Position(column = 1, row = 1)])
    }

    @Test
    fun getByRowThenColumn() {
        val field = GameField.fromString(text)
        assertEquals(Tile.C, field[0][2])
        assertEquals(Row(Tile.D, Tile.E, Tile.Hole), field.getRow(1))
        assertEquals(field.getRow(0), field[0])
    }

    @Test
    fun readOutsideFieldReturnsOutOfSpace() {
        val field = GameField.fromString(text)
        assertEquals(Tile.OutOfSpace, field[-1, 0])
        assertEquals(Tile.OutOfSpace, field[3, 0])
        assertEquals(Tile.OutOfSpace, field[0, -1])
        assertEquals(Tile.OutOfSpace, field[0, 2])
        assertEquals(Tile.OutOfSpace, field[Position(5, 5)])
        assertEquals(Tile.OutOfSpace, field[0][3])
        assertEquals(Tile.OutOfSpace, field[2][0])
    }

    @Test
    fun rowOutsideFieldIsOutOfSpaceRow() {
        val field = GameField.fromString(text)
        assertEquals(Row.outOfSpace(), field.getRow(-1))
        assertEquals(Row.outOfSpace(), field[2])
    }

    @Test
    fun setByColumnAndRow() {
        val field = GameField(2, 2)
        field[1, 0] = Tile.A
        assertEquals("[H, A]\n[H, H]", field.toString())
    }

    @Test
    fun setByPosition() {
        val field = GameField(2, 2)
        field[Position(column = 0, row = 1)] = Tile.C
        assertEquals("[H, H]\n[C, H]", field.toString())
    }

    @Test
    fun setThroughReturnedRowChangesField() {
        val field = GameField(3, 2)
        field[1][2] = "B"
        field[0][0] = Tile.D
        assertEquals(Tile.B, field[2, 1])
        assertEquals("[D, H, H]\n[H, H, B]", field.toString())
    }

    @Test
    fun setOutsideFieldIsIgnored() {
        val field = GameField.fromString(text)
        field[-1, 0] = Tile.A
        field[3, 0] = Tile.A
        field[0, 2] = Tile.A
        field[Position(-1, -1)] = Tile.A
        field[5][0] = Tile.A
        assertEquals(text, field.toString())
    }

    @Test
    fun getColumnFromTopToBottom() {
        val field = GameField.fromString(text)
        assertEquals(listOf(Tile.A, Tile.D), field.getColumn(0))
        assertEquals(listOf(Tile.C, Tile.Hole), field.getColumn(2))
    }

    @Test
    fun getColumnOutsideFieldFails() {
        val field = GameField.fromString(text)
        assertFailsWith<IllegalArgumentException> { field.getColumn(-1) }
        assertFailsWith<IllegalArgumentException> { field.getColumn(3) }
    }

    @Test
    fun getTileCell() {
        val field = GameField.fromString(text)
        assertEquals(TileCell(Tile.E, Position(1, 1)), field.getTileCell(column = 1, row = 1))
        assertEquals(TileCell(Tile.C, Position(2, 0)), field.getTileCell(Position(2, 0)))
        assertEquals(TileCell(Tile.A, Position(0, 0)), field.getTileCell())
        assertEquals(TileCell(Tile.OutOfSpace, Position(9, 9)), field.getTileCell(9, 9))
    }

    @Test
    fun cloneIsIndependent() {
        val field = GameField.fromString(text)
        val copy = field.clone()
        assertEquals(field.toString(), copy.toString())
        assertEquals(field.columnsSize, copy.columnsSize)
        assertEquals(field.rowSize, copy.rowSize)

        copy[0, 0] = Tile.E
        copy[1][1] = Tile.A
        assertEquals(text, field.toString())

        field[2, 0] = Tile.Hole
        assertEquals(Tile.C, copy[2, 0])
    }

    @Test
    fun copyFromKeepsRowObjects() {
        val field = GameField.fromString(text)
        val firstRow = field[0]
        field.copyFrom(GameField.fromString("[E, E, E]\n[A, A, A]"))
        assertEquals("[E, E, E]\n[A, A, A]", field.toString())
        assertEquals(Row(Tile.E, Tile.E, Tile.E), firstRow)
    }

    @Test
    fun copyFromRejectsOtherSize() {
        assertFailsWith<IllegalArgumentException> { GameField(2, 2).copyFrom(GameField(3, 2)) }
    }

    @Test
    fun toStringHasNoTrailingNewLine() {
        assertEquals("[A, H]\n[H, B]", GameField.fromString("[A, H]\n[H, B]").toString())
    }

    @Test
    fun fromStringAcceptsCellsWithoutSpaces() {
        assertEquals(text, GameField.fromString("[A,B,C]\n[D,E,H]").toString())
    }

    @Test
    fun fromStringIgnoresIndentationAndBlankLines() {
        val field = GameField.fromString(
            """

                [A, B,C]
                  [ D ,E, H ]

            """,
        )
        assertEquals(text, field.toString())
    }

    @Test
    fun fromStringThenToStringRoundTrip() {
        val level = "[D, B, A, B, D]\n[B, E, C, A, B]\n[W, H, C, C, B]"
        val field = GameField.fromString(level)
        assertEquals(5, field.columnsSize)
        assertEquals(3, field.rowSize)
        assertEquals(level, field.toString())
    }

    @Test
    fun fromStringRejectsUnknownLetter() {
        assertFailsWith<IllegalArgumentException> { GameField.fromString("[A, X]") }
    }

    @Test
    fun fromStringRejectsMalformedText() {
        assertFailsWith<IllegalArgumentException> { GameField.fromString("") }
        assertFailsWith<IllegalArgumentException> { GameField.fromString("A, B") }
        assertFailsWith<IllegalArgumentException> { GameField.fromString("[A, B]\n[C]") }
    }
}
