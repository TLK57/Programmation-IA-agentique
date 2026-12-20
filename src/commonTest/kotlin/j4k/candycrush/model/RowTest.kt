package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class RowTest {

    @Test
    fun constructeurAvecTailleInitialiseDesTrous() {
        val row = Row(rowSize = 4)

        assertEquals(4, row.size())
        for (col in 0 until 4) {
            assertEquals(Tile.Hole, row[col])
        }
        assertEquals("[H, H, H, H]", row.toString())
    }

    @Test
    fun constructeurVarargEtToString() {
        val row = Row(Tile.A, Tile.Hole, Tile.B)

        assertEquals(3, row.size())
        assertEquals(Tile.A, row[0])
        assertEquals(Tile.Hole, row[1])
        assertEquals(Tile.B, row[2])
        assertEquals("[A, H, B]", row.toString())
    }

    @Test
    fun accesHorsLigneRenvoieOutOfSpace() {
        val row = Row(Tile.A, Tile.B)

        assertEquals(Tile.OutOfSpace, row[-1])
        assertEquals(Tile.OutOfSpace, row[2])
        assertEquals(Tile.OutOfSpace, row[100])
    }

    @Test
    fun modificationParTileEtParShortName() {
        val row = Row(3)
        row[0] = Tile.C
        row[1] = "E"
        row[2] = "W"

        assertEquals("[C, E, W]", row.toString())
        assertFailsWith<IllegalArgumentException> { row[0] = "Z" }
    }

    @Test
    fun egaliteEtHashCode() {
        val r1 = Row(Tile.A, Tile.B, Tile.Hole)
        val r2 = Row(3).apply {
            this[0] = "A"
            this[1] = Tile.B
        }
        val r3 = Row(Tile.A, Tile.C, Tile.Hole)

        assertEquals(r1, r2)
        assertEquals(r1.hashCode(), r2.hashCode())
        assertNotEquals(r1, r3)
    }

    @Test
    fun outOfSpaceEstConstantEtEgalALuiMeme() {
        val oos1 = Row.outOfSpace()
        val oos2 = Row.outOfSpace()

        assertEquals(oos1, oos2)
        assertEquals(oos1.hashCode(), oos2.hashCode())
        assertEquals(Tile.OutOfSpace, oos1[-5])
        assertEquals(Tile.OutOfSpace, oos1[0])
        assertEquals(Tile.OutOfSpace, oos1[10])

        oos1[0] = Tile.A
        assertEquals(Tile.OutOfSpace, oos2[0])
    }
}
