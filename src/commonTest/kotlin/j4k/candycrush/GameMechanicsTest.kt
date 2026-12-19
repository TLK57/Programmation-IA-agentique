package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests unitaires pour [GameMechanics] couvrant échanges, alignements, chute et remplissage.
 */
class GameMechanicsTest {

    @Test
    fun testSwapAndSwapValidity() {
        val field = GameField.fromString(
            """
            [A, A, B, A]
            [C, D, A, E]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)
        val snapshot = field.toString()

        // Échange valide : (2, 0)=B et (2, 1)=A forment A,A,A sur la ligne 0
        assertTrue(mechanics.isSwapAllowed(Position(2, 0), Position(2, 1)))
        // isSwapAllowed ne modifie pas la grille
        assertEquals(snapshot, field.toString())

        // Échange invalide : ne forme aucun alignement
        assertFalse(mechanics.isSwapAllowed(Position(0, 1), Position(1, 1)))
        assertEquals(snapshot, field.toString())

        // Échange diagonal ou distant interdit
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(1, 1)))
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(2, 0)))

        // Échange hors grille ou avec un trou interdit
        field[3, 1] = Tile.Hole
        assertFalse(mechanics.isSwapAllowed(Position(2, 1), Position(3, 1)))
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(-1, 0)))

        // swapTiles échange bien les deux cases et removeTile place un trou
        mechanics.swapTiles(Position(2, 0), Position(2, 1))
        assertEquals(Tile.A, field[2, 0])
        assertEquals(Tile.B, field[2, 1])
        assertEquals(field.toString(), mechanics.toString())

        mechanics.removeTile(Position(2, 1))
        assertEquals(Tile.Hole, field[2, 1])
        mechanics.removeTile(Position(-1, -1))
        assertEquals(Tile.OutOfSpace, field[-1, -1])
    }

    @Test
    fun testAlignmentsThreeLongCrossAndHoles() {
        val field = GameField.fromString(
            """
            [B, B, A, B, B, B]
            [C, D, A, E, C, D]
            [A, A, A, A, A, A]
            [D, E, A, B, C, E]
            [H, H, H, D, E, B]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        // Suite horizontale de 6 bonbons A en ligne 2
        val horizontal6 = mechanics.getHorizontalSurroundings(Position(2, 2))
        assertEquals(6, horizontal6.size)
        assertEquals((0..5).map { Position(it, 2) }, horizontal6.map { it.position })

        // Suite verticale de 4 bonbons A en colonne 2
        val vertical4 = mechanics.getVerticalSurroundings(Position(2, 2))
        assertEquals(4, vertical4.size)
        assertEquals((0..3).map { Position(2, it) }, vertical4.map { it.position })

        // Croisement en (2, 2) : vertical d'abord puis horizontal, (2, 2) apparaît deux fois
        val connected = mechanics.getConnectedTiles(Position(2, 2))
        assertEquals(10, connected.size)
        assertEquals(2, connected.count { it.position == Position(2, 2) })
        assertTrue(mechanics.isInRowWithThree(Position(2, 2)))

        // 3 bonbons en (3..5, 0)
        assertTrue(mechanics.isInRowWithThree(Position(4, 0)))

        // Les trous ne forment jamais d'alignement même à 3 consécutifs
        assertFalse(mechanics.isInRowWithThree(Position(1, 4)))
        assertTrue(mechanics.getConnectedTiles(Position(1, 4)).isEmpty())
        assertEquals(listOf(field.getTileCell(1, 4)), mechanics.getHorizontalSurroundings(Position(1, 4)))
    }

    @Test
    fun testDropToGroundAndDropAllToGround() {
        val field = GameField.fromString(
            """
            [A, D]
            [H, H]
            [B, E]
            [H, H]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        val firstMove = mechanics.getNextDropMove(0)
        assertEquals(GameMechanics.Move(target = Position(0, 3), tile = Position(0, 2)), firstMove)

        val allMoves = mechanics.dropAllToGround()
        assertEquals(4, allMoves.size)
        assertEquals("[H, H]\n[H, H]\n[A, D]\n[B, E]", field.toString())
        assertNull(mechanics.getNextDropMove(0))
        assertNull(mechanics.getNextDropMove(1))
    }

    @Test
    fun testFillOrderAndInsertMoves() {
        val field = GameField.fromString(
            """
            [H, H, A]
            [H, B, C]
            [D, E, H]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        val empty = mechanics.listEmptyCells()
        assertEquals(4, empty.size)

        val fedPerColumn = mutableListOf<Int>()
        val sequence = listOf(Tile.A, Tile.B, Tile.C, Tile.D).iterator()
        val insertMoves = mechanics.getNewTileMoves { col ->
            fedPerColumn.add(col)
            sequence.next()
        }

        // Ordre imposé : ligne la plus basse (row 2) vers ligne la plus haute (row 0)
        assertEquals(
            listOf(
                Position(2, 2),
                Position(0, 1),
                Position(0, 0),
                Position(1, 0)
            ),
            insertMoves.map { it.target }
        )
        assertEquals(listOf(2, 0, 0, 1), fedPerColumn)
        assertEquals(insertMoves.sorted(), insertMoves)

        // getNewTileMoves ne modifie pas la grille
        assertEquals(Tile.Hole, field[0, 0])

        mechanics.insert(insertMoves)
        assertEquals(
            "[C, D, A]\n[B, B, C]\n[D, E, A]",
            field.toString()
        )
    }
}
