package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameMechanicsTest {

    @Test
    fun swapTilesEchangeDeuxCasesEtToStringRefleteLaGrille() {
        val field = GameField.fromString(
            """
            [A, B]
            [C, D]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        mechanics.swapTiles(Position(0, 0), Position(1, 0))

        assertEquals(Tile.B, field[0, 0])
        assertEquals(Tile.A, field[1, 0])
        assertEquals("[B, A]\n[C, D]", mechanics.toString())
    }

    @Test
    fun removeTilePlaceUnTrou() {
        val field = GameField.fromString("[A, B, C]")
        val mechanics = GameMechanics(field)

        mechanics.removeTile(Position(1, 0))

        assertEquals(Tile.Hole, field[1, 0])
        assertEquals("[A, H, C]", field.toString())
    }

    @Test
    fun alignementHorizontalDeTroisEtDeSix() {
        val field = GameField.fromString(
            """
            [A, A, A, B, C, D]
            [E, E, E, E, E, E]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        val match3 = mechanics.getHorizontalSurroundings(Position(1, 0))
        assertEquals(
            listOf(Position(0, 0), Position(1, 0), Position(2, 0)),
            match3.map { it.position }
        )
        assertTrue(mechanics.isInRowWithThree(Position(0, 0)))
        assertFalse(mechanics.isInRowWithThree(Position(3, 0)))

        val match6 = mechanics.getHorizontalSurroundings(Position(4, 1))
        assertEquals(6, match6.size)
        assertEquals((0..5).map { Position(it, 1) }, match6.map { it.position })
        assertTrue(mechanics.isInRowWithThree(Position(4, 1)))
        assertEquals(match6, mechanics.getConnectedTiles(Position(4, 1)))
    }

    @Test
    fun alignementVerticalDeTroisEtDeSix() {
        val field = GameField.fromString(
            """
            [A, E]
            [A, E]
            [A, E]
            [B, E]
            [C, E]
            [D, E]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        val match3 = mechanics.getVerticalSurroundings(Position(0, 2))
        assertEquals(
            listOf(Position(0, 0), Position(0, 1), Position(0, 2)),
            match3.map { it.position }
        )
        assertTrue(mechanics.isInRowWithThree(Position(0, 1)))

        val match6 = mechanics.getVerticalSurroundings(Position(1, 3))
        assertEquals(6, match6.size)
        assertEquals((0..5).map { Position(1, it) }, match6.map { it.position })
        assertEquals(match6, mechanics.getConnectedTiles(Position(1, 3)))
    }

    @Test
    fun croisementEnTEtEnLVerticalPuisHorizontal() {
        val field = GameField.fromString(
            """
            [B, A, C, D]
            [A, A, A, E]
            [B, A, D, C]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)
        val center = Position(1, 1)

        val connected = mechanics.getConnectedTiles(center)
        val expectedPositions = listOf(
            Position(1, 0), Position(1, 1), Position(1, 2),
            Position(0, 1), Position(1, 1), Position(2, 1)
        )
        assertEquals(expectedPositions, connected.map { it.position })
        assertEquals(2, connected.count { it.position == center })
    }

    @Test
    fun trousEtHorsGrilleNeFormentJamaisAlignement() {
        val field = GameField.fromString(
            """
            [H, H, H, H]
            [A, H, A, A]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        val holeHoriz = mechanics.getHorizontalSurroundings(Position(1, 0))
        assertEquals(listOf(field.getTileCell(1, 0)), holeHoriz)
        val holeVert = mechanics.getVerticalSurroundings(Position(1, 0))
        assertEquals(listOf(field.getTileCell(1, 0)), holeVert)

        assertFalse(mechanics.isInRowWithThree(Position(1, 0)))
        assertTrue(mechanics.getConnectedTiles(Position(1, 0)).isEmpty())
        assertFalse(mechanics.isInRowWithThree(Position(2, 1)))

        val oos = mechanics.getHorizontalSurroundings(Position(-1, 0))
        assertEquals(listOf(field.getTileCell(-1, 0)), oos)
        assertTrue(mechanics.getConnectedTiles(Position(-1, 0)).isEmpty())
    }

    @Test
    fun isSwapAllowedVerifieReglesEtLaisseLaGrilleIdentique() {
        val field = GameField.fromString(
            """
            [A, B, A, A]
            [C, A, D, E]
            [H, C, B, E]
            """.trimIndent()
        )
        val snapshot = field.toString()
        val mechanics = GameMechanics(field)

        // Échange valide : (1, 0) <-> (1, 1) forme [A, A, A, A] en ligne 0
        assertTrue(mechanics.isSwapAllowed(Position(1, 0), Position(1, 1)))
        assertEquals(snapshot, field.toString())

        // Échange invalide : aucun alignement formé
        assertFalse(mechanics.isSwapAllowed(Position(0, 1), Position(1, 1)))
        assertEquals(snapshot, field.toString())

        // Échange refusé avec un trou, en diagonale, ou à distance > 1, ou hors grille
        assertFalse(mechanics.isSwapAllowed(Position(0, 2), Position(0, 1)))
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(1, 1)))
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(2, 0)))
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(-1, 0)))
        assertEquals(snapshot, field.toString())
    }
}
