package j4k.candycrush.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class RowTest {
    @Test
    fun constructorsAccessAndModifyTiles() {
        val empty = Row(3)
        assertEquals(listOf(Tile.Hole, Tile.Hole, Tile.Hole), (0..2).map { empty[it] })

        val row = Row(Tile.A, Tile.B)
        assertEquals(2, row.size())
        assertEquals(Tile.A, row[0])
        assertEquals(Tile.OutOfSpace, row[-1])
        assertEquals(Tile.OutOfSpace, row[2])

        row[0] = Tile.C
        row[1] = "E"
        assertEquals("[C, E]", row.toString())
        assertEquals(row, Row(Tile.C, Tile.E))
        assertEquals(row.hashCode(), Row(Tile.C, Tile.E).hashCode())
        assertNotEquals(row, Row(Tile.C, Tile.D))
    }

    @Test
    fun outOfSpaceRowsAreEqualAndAlwaysReadOutOfSpace() {
        val first = Row.outOfSpace()
        val second = Row.outOfSpace()

        assertEquals(first, second)
        assertEquals(Tile.OutOfSpace, first[-1])
        assertEquals(Tile.OutOfSpace, first[0])
        assertEquals(0, first.size())
    }
}
