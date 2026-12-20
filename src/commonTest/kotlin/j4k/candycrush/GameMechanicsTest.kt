package j4k.candycrush

import j4k.candycrush.GameMechanics.InsertMove
import j4k.candycrush.GameMechanics.Move
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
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

    @Test
    fun getNextDropMoveEtMoveDeplacentDuBasVersLeHaut() {
        val field = GameField.fromString(
            """
            [A]
            [H]
            [B]
            [H]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        val firstMove = mechanics.getNextDropMove(column = 0)
        assertEquals(Move(target = Position(0, 3), tile = Position(0, 2)), firstMove)
        mechanics.move(firstMove!!)

        assertEquals("[A]\n[H]\n[H]\n[B]", field.toString())

        val secondMove = mechanics.getNextDropMove(column = 0)
        assertEquals(Move(target = Position(0, 2), tile = Position(0, 0)), secondMove)
        mechanics.move(secondMove!!)

        assertEquals("[H]\n[H]\n[A]\n[B]", field.toString())
        assertNull(mechanics.getNextDropMove(column = 0))
    }

    @Test
    fun dropToGroundEtDropAllToGroundConserventOrdreVerticalEtGaucheADroite() {
        val field = GameField.fromString(
            """
            [A, D]
            [H, H]
            [B, E]
            [H, H]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        val moves = mechanics.dropAllToGround()

        assertEquals(
            listOf(
                Move(target = Position(0, 3), tile = Position(0, 2)),
                Move(target = Position(0, 2), tile = Position(0, 0)),
                Move(target = Position(1, 3), tile = Position(1, 2)),
                Move(target = Position(1, 2), tile = Position(1, 0))
            ),
            moves
        )
        assertEquals(
            """
            [H, H]
            [H, H]
            [A, D]
            [B, E]
            """.trimIndent(),
            field.toString()
        )
    }

    @Test
    fun listEmptyCellsEtInsertMoveOrdreNaturel() {
        val field = GameField.fromString(
            """
            [H, A]
            [B, H]
            [H, C]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)

        val empty = mechanics.listEmptyCells().toSet()
        assertEquals(setOf(Position(0, 0), Position(1, 1), Position(0, 2)), empty)

        val unsorted = listOf(
            InsertMove(Position(0, 0), Tile.A),
            InsertMove(Position(0, 2), Tile.B),
            InsertMove(Position(1, 1), Tile.C)
        )
        assertEquals(
            listOf(
                InsertMove(Position(0, 2), Tile.B),
                InsertMove(Position(1, 1), Tile.C),
                InsertMove(Position(0, 0), Tile.A)
            ),
            unsorted.sorted()
        )
    }

    @Test
    fun getNewTileMovesRemplitDeBasEnHautSansModifierLaGrillePuisInsert() {
        val level = Level(
            levelData = """
                [H, H]
                [H, C]
                [A, B]
            """.trimIndent(),
            reserveData = """
                [E, D]
                [D, E]
            """.trimIndent()
        )
        val mechanics = GameMechanics(level.field)
        val beforeFill = level.field.toString()

        val insertMoves = mechanics.getNewTileMoves { col -> level.getNextTile(col) }

        // La grille ne doit pas avoir été modifiée par getNewTileMoves
        assertEquals(beforeFill, level.field.toString())

        // Ligne 1 d'abord (col 0 -> D), puis ligne 0 (col 0 -> E, col 1 -> E)
        assertEquals(
            listOf(
                InsertMove(target = Position(0, 1), tile = Tile.D),
                InsertMove(target = Position(0, 0), tile = Tile.E),
                InsertMove(target = Position(1, 0), tile = Tile.E)
            ),
            insertMoves
        )

        mechanics.insert(insertMoves)
        assertEquals(
            """
            [E, E]
            [D, C]
            [A, B]
            """.trimIndent(),
            level.field.toString()
        )
    }
}
