package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid
import kotlin.test.*

class GameFieldTest {
    @Test fun textRoundTripAndWhitespace() {
        val field = GameField.fromString("\n  [A, H]\n[B,C] \n")
        assertEquals("[A, H]\n[B, C]", field.toString())
        assertEquals(field.toString(), GameField.fromString(field.toString()).toString())
    }

    @Test fun accessesMutationColumnsAndCells() {
        val field = GameField.fromString("[A, B]\n[C, D]")
        field[0][1] = "E"
        field[PositionGrid.Position(0, 1)] = Tile.Hole
        assertEquals(Tile.E, field[1, 0])
        assertEquals(listOf(Tile.E, Tile.D), field.getColumn(1))
        assertEquals(TileCell(Tile.D, PositionGrid.Position(1, 1)), field.getTileCell(1, 1))
        assertFailsWith<IllegalArgumentException> { field.getColumn(-1) }
    }

    @Test fun outOfGridAndClone() {
        val field = GameField.fromString("[A, B]\n[C, D]")
        assertEquals(Tile.OutOfSpace, field[-1, 0])
        assertEquals(Tile.OutOfSpace, field[0, 2])
        assertEquals(Tile.OutOfSpace, field[2, 0])
        assertEquals(Tile.OutOfSpace, field[2][0])
        assertEquals(Row.outOfSpace(), field[-1])
        val copy = field.clone()
        copy[0, 0] = Tile.E
        assertEquals(Tile.A, field[0, 0])
    }
}
