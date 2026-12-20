package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class GameFieldTest {

    @Test
    fun grilleInitialiseeAvecDesTrous() {
        val field = GameField(columnsSize = 3, rowSize = 2)

        assertEquals(3, field.columnsSize)
        assertEquals(2, field.rowSize)
        assertEquals("[H, H, H]\n[H, H, H]", field.toString())
    }

    @Test
    fun accesEtModificationParCoordonneesPositionEtLigne() {
        val field = GameField(columnsSize = 4, rowSize = 3)

        field[1, 0] = Tile.A
        field[PositionGrid.Position(column = 2, row = 1)] = Tile.B
        field[1][3] = "D"
        field.getRow(2)[0] = Tile.E

        assertEquals(Tile.A, field[1, 0])
        assertEquals(Tile.B, field[PositionGrid.Position(2, 1)])
        assertEquals(Tile.D, field[3, 1])
        assertEquals(Tile.E, field[0, 2])
    }

    @Test
    fun accesHorsGrilleRenvoieOutOfSpaceEtRowOutOfSpace() {
        val field = GameField(columnsSize = 2, rowSize = 2)
        field[0, 0] = Tile.A

        assertEquals(Tile.OutOfSpace, field[-1, 0])
        assertEquals(Tile.OutOfSpace, field[2, 0])
        assertEquals(Tile.OutOfSpace, field[0, -1])
        assertEquals(Tile.OutOfSpace, field[0, 2])
        assertEquals(Tile.OutOfSpace, field[PositionGrid.Position(5, 5)])

        assertEquals(Row.outOfSpace(), field[-1])
        assertEquals(Row.outOfSpace(), field.getRow(2))
        assertEquals(Tile.OutOfSpace, field[-1][0])
        assertEquals(Tile.OutOfSpace, field.getRow(99)[1])
    }

    @Test
    fun getColumnDeHautEnBasEtHorsBornes() {
        val field = GameField.fromString(
            """
            [A, B]
            [C, D]
            [E, H]
            """.trimIndent()
        )

        assertEquals(listOf(Tile.A, Tile.C, Tile.E), field.getColumn(column = 0))
        assertEquals(listOf(Tile.B, Tile.D, Tile.Hole), field.getColumn(column = 1))

        assertFailsWith<IllegalArgumentException> { field.getColumn(-1) }
        assertFailsWith<IllegalArgumentException> { field.getColumn(2) }
    }

    @Test
    fun getTileCellDansEtHorsGrille() {
        val field = GameField.fromString(
            """
            [A, B]
            [C, D]
            """.trimIndent()
        )

        assertEquals(TileCell(Tile.A, PositionGrid.Position(0, 0)), field.getTileCell())
        assertEquals(TileCell(Tile.D, PositionGrid.Position(1, 1)), field.getTileCell(column = 1, row = 1))
        assertEquals(
            TileCell(Tile.C, PositionGrid.Position(0, 1)),
            field.getTileCell(PositionGrid.Position(0, 1))
        )
        assertEquals(
            TileCell(Tile.OutOfSpace, PositionGrid.Position(2, 0)),
            field.getTileCell(column = 2, row = 0)
        )
    }

    @Test
    fun cloneCreeUneCopieIndependante() {
        val original = GameField.fromString(
            """
            [A, B]
            [C, D]
            """.trimIndent()
        )
        val copy = original.clone()

        assertEquals(original, copy)
        copy[0, 0] = Tile.Hole
        copy[1][1] = "E"

        assertEquals(Tile.A, original[0, 0])
        assertEquals(Tile.D, original[1, 1])
        assertNotEquals(original, copy)
    }

    @Test
    fun notationTexteToStringEtFromString() {
        val raw = """
                [D,B,A,B,D]
                
                  [B, E, C, A, B]
                [H,  C, E, W, D]
        """
        val field = GameField.fromString(raw)

        assertEquals(5, field.columnsSize)
        assertEquals(3, field.rowSize)
        assertEquals(Tile.D, field[0, 0])
        assertEquals(Tile.Hole, field[0, 2])
        assertEquals(Tile.Wall, field[3, 2])

        val expectedString = "[D, B, A, B, D]\n[B, E, C, A, B]\n[H, C, E, W, D]"
        assertEquals(expectedString, field.toString())
        assertEquals(field, GameField.fromString(field.toString()))
    }

    @Test
    fun fromStringRejetteLignesInvalidesOuIncoherentes() {
        assertFailsWith<IllegalArgumentException> {
            GameField.fromString("[A, B]\n[C]")
        }
        assertFailsWith<IllegalArgumentException> {
            GameField.fromString("A, B")
        }
        assertFailsWith<IllegalArgumentException> {
            GameField.fromString("[A, X]")
        }
    }
}
