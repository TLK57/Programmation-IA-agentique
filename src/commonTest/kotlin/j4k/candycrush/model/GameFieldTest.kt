package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame

class GameFieldTest {
    @Test
    fun initializesAccessesAndModifiesGrid() {
        val field = GameField(columnsSize = 3, rowSize = 2)

        assertEquals("[H, H, H]\n[H, H, H]", field.toString())
        field[1][2] = "B"
        field[0, 1] = Tile.A
        field[PositionGrid.Position(2, 1)] = Tile.C

        assertEquals(Tile.B, field[2, 1])
        assertEquals(Tile.A, field[PositionGrid.Position(0, 1)])
        assertEquals("[H, H, H]\n[A, H, C]", field.toString())
    }

    @Test
    fun accessesOutsideGridReturnOutOfSpace() {
        val field = GameField.fromString("[A, B]\n[C, D]")

        assertEquals(Tile.OutOfSpace, field[-1, 0])
        assertEquals(Tile.OutOfSpace, field[2, 0])
        assertEquals(Tile.OutOfSpace, field[0, -1])
        assertEquals(Tile.OutOfSpace, field[0, 2])
        assertEquals(Tile.OutOfSpace, field[PositionGrid.Position(2, 1)])

        assertEquals(Row.outOfSpace(), field[-1])
        assertEquals(Row.outOfSpace(), field[2])
        assertEquals(Tile.OutOfSpace, field[2][0])
        assertEquals(Tile.OutOfSpace, field[-1][10])
    }

    @Test
    fun columnAndTileCellAccessWork() {
        val field = GameField.fromString("[A, B]\n[C, D]")

        assertEquals(listOf(Tile.B, Tile.D), field.getColumn(1))
        assertFailsWith<IllegalArgumentException> { field.getColumn(-1) }
        assertFailsWith<IllegalArgumentException> { field.getColumn(2) }
        assertEquals(TileCell(Tile.A, PositionGrid.Position()), field.getTileCell())
        assertEquals(TileCell(Tile.D, PositionGrid.Position(1, 1)), field.getTileCell(1, 1))
        assertEquals(
            TileCell(Tile.C, PositionGrid.Position(0, 1)),
            field.getTileCell(PositionGrid.Position(0, 1))
        )
    }

    @Test
    fun cloneIsIndependent() {
        val original = GameField.fromString("[A, B]\n[C, D]")
        val copy = original.clone()

        assertEquals(original.toString(), copy.toString())
        assertNotSame(original, copy)
        copy[0, 0] = Tile.E
        assertEquals(Tile.A, original[0, 0])
        assertEquals(Tile.E, copy[0, 0])
    }

    @Test
    fun parsesAndPrintsNotationWithOptionalSpacesAndBlankLines() {
        val field = GameField.fromString(
            """
                [A, B, H]

                  [C,D,E]
            """.trimIndent()
        )

        assertEquals(3, field.columnsSize)
        assertEquals(2, field.rowSize)
        assertEquals("[A, B, H]\n[C, D, E]", field.toString())
    }

    @Test
    fun malformedOrNonRectangularNotationIsRejected() {
        assertFailsWith<IllegalArgumentException> { GameField.fromString("") }
        assertFailsWith<IllegalArgumentException> { GameField.fromString("[A, X]") }
        assertFailsWith<IllegalArgumentException> { GameField.fromString("[A, B]\n[C]") }
        assertFailsWith<IllegalArgumentException> { GameField.fromString("[A,,B]") }
    }
}
