package j4k.candycrush

import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.Row
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileObjective
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameRulesTest {
    @Test
    fun `notation texte et acces hors grille`() {
        val field = GameField.fromString(
            """
                [A,B, H]

                    [C, D,E]
            """.trimIndent()
        )
        assertEquals("[A, B, H]\n[C, D, E]", field.toString())
        assertEquals(Tile.OutOfSpace, field[-1, 0])
        assertEquals(Tile.OutOfSpace, field[3, 0])
        assertEquals(Row.outOfSpace(), field.getRow(-1))
        assertEquals(Tile.OutOfSpace, field.getRow(-1)[0])
        assertEquals(listOf(Tile.B, Tile.D), field.getColumn(1))
        assertFailsWithIllegalArgument { field.getColumn(3) }
        assertEquals(Tile.Hole, Tile.getTile("H"))
        assertEquals("O", Tile.OutOfSpace.shortName())
    }

    @Test
    fun `ligne modifiable et copie independante`() {
        val field = GameField.fromString("[A, H]\n[B, C]")
        field[0][1] = "E"
        assertEquals("[A, E]\n[B, C]", field.toString())
        val copy = field.clone()
        copy[0, 0] = Tile.D
        assertEquals(Tile.A, field[0, 0])
        assertNotEquals(field, copy)
        assertEquals(Row(Tile.A, Tile.E), field[0])
        assertEquals(Row(Tile.A, Tile.E).hashCode(), field[0].hashCode())
    }

    @Test
    fun `echange valide et invalide sans effet de verification`() {
        val field = GameField.fromString("[A, B, A]\n[B, A, C]\n[C, B, A]")
        val mechanics = GameMechanics(field)
        val before = field.toString()
        assertTrue(mechanics.isSwapAllowed(Position(1, 0), Position(1, 1)))
        assertEquals(before, field.toString())
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(1, 0)))
        assertFalse(mechanics.isSwapAllowed(Position(0, 0), Position(2, 0)))
        assertFalse(mechanics.isSwapAllowed(Position(-1, 0), Position(0, 0)))
        mechanics.swapTiles(Position(1, 0), Position(1, 1))
        assertEquals(Tile.A, field[1, 0])
    }

    @Test
    fun `alignements horizontaux verticaux longs croises et trous`() {
        val field = GameField.fromString(
            """
                [A, B, A, H, C]
                [A, B, A, H, C]
                [A, A, A, A, C]
                [A, E, A, D, C]
            """.trimIndent()
        )
        val mechanics = GameMechanics(field)
        assertEquals(4, mechanics.getHorizontalSurroundings(Position(0, 2)).size)
        assertTrue(mechanics.isInRowWithThree(Position(0, 2)))
        assertEquals(4, mechanics.getVerticalSurroundings(Position(2, 0)).size)
        assertEquals(8, mechanics.getConnectedTiles(Position(2, 2)).size)
        assertEquals(1, mechanics.getHorizontalSurroundings(Position(3, 0)).size)
        assertTrue(mechanics.getConnectedTiles(Position(3, 0)).isEmpty())
        assertEquals(
            3,
            GameMechanics(GameField.fromString("[A,A,A]"))
                .getHorizontalSurroundings(Position(1, 0)).size
        )
        assertEquals(6, GameMechanics(GameField.fromString("[A,A,A,A,A,A]"))
            .getHorizontalSurroundings(Position(4, 0)).size)
    }

    @Test
    fun `chute conserve ordre et remplit du bas vers le haut`() {
        val field = GameField.fromString("[A, H]\n[H, H]\n[C, A]\n[D, B]")
        val mechanics = GameMechanics(field)
        val moves = mechanics.dropAllToGround()
        assertEquals(Move(Position(0, 1), Position(0, 0)), moves.first())
        assertEquals("[H, H]\n[A, H]\n[C, A]\n[D, B]", field.toString())
        assertEquals(listOf(Position(1, 0)), mechanics.listEmptyCells().filter { it.column == 1 && it.row == 0 })
        val callOrder = mutableListOf<Int>()
        val insertions = mechanics.getNewTileMoves { column ->
            callOrder += column
            if (column == 1) Tile.E else Tile.B
        }
        assertEquals(listOf(Position(1, 1), Position(0, 0), Position(1, 0)), insertions.map { it.target })
        assertEquals(listOf(1, 0, 1), callOrder)
        mechanics.insert(insertions)
        assertEquals("[B, E]\n[A, E]\n[C, A]\n[D, B]", field.toString())
    }

    @Test
    fun `reserve distribue les bonbons du bas vers le haut`() {
        val level = Level("[A, B]\n[B, A]", "[B, D]\n[A, C]")
        assertEquals(Tile.A, level.getNextTile(0))
        assertEquals(Tile.B, level.getNextTile(0))
        assertEquals("[H, D]\n[H, C]", level.reserve.toString())
        assertEquals(42, level.initialMoves)
        assertEquals(listOf(TileObjective(Tile.A, 18), TileObjective(Tile.C, 22)), level.objectives)
    }

    @Test
    fun `position grille convertit pixels et positions`() {
        val grid = PositionGrid(x = 10, y = 20, columns = 5, rows = 9, tileSize = 100)
        assertEquals(210.0, grid.getPosition(2, 3).x)
        assertEquals(320.0, grid.getPosition(2, 3).y)
        assertEquals(Position(2, 3), grid.getField(239, 329))
        assertTrue(grid.isOnGrid(Position(4, 8)))
        assertFalse(grid.isOnGrid(Position(5, 8)))
    }

    @Test
    fun `score multiplicateur et victoire apres coup complet`() {
        val level = Level(
            "[A, B, A]\n[B, A, C]\n[C, B, A]",
            objectives = listOf(TileObjective(Tile.A, 3)),
            initialMoves = 1
        )
        val refills = listOf(Tile.E, Tile.D, Tile.E)
        var index = 0
        val session = GameSession(level, tileStore = { refills[index++] })
        val result = session.playSwap(Position(1, 0), Position(1, 1))
        assertTrue(result.accepted)
        assertEquals(1, result.waves.size)
        assertEquals(3, result.waves.single().removed.size)
        assertEquals(60, result.waves.single().points)
        assertEquals(1, result.waves.single().multiplier)
        assertEquals(60, session.score)
        assertEquals(0, session.remainingFor(Tile.A))
        assertEquals(GameState.WON, session.state)
    }

    @Test
    fun `multiplicateur double les alignements formes simultanement`() {
        val level = Level(
            "[C, A, B, D]\n[D, B, A, C]\n[C, A, B, D]",
            objectives = listOf(TileObjective(Tile.A, 3), TileObjective(Tile.B, 3)),
            initialMoves = 1
        )
        val refills = listOf(Tile.C, Tile.D, Tile.D, Tile.C, Tile.C, Tile.D)
        var index = 0
        val session = GameSession(level, tileStore = { refills[index++] })
        val result = session.playSwap(Position(1, 1), Position(2, 1))
        assertTrue(result.accepted)
        assertEquals(6, result.waves.first().removed.size)
        assertEquals(2, result.waves.first().multiplier)
        assertEquals(240, session.score)
    }

    @Test
    fun `reaction en chaine augmente le multiplicateur et le score`() {
        val level = Level(
            "[A, B, A]\n[B, A, C]\n[C, B, A]",
            objectives = listOf(TileObjective(Tile.A, 99)),
            initialMoves = 2
        )
        val refills = listOf(Tile.A, Tile.A, Tile.A, Tile.E, Tile.D, Tile.E)
        var index = 0
        val session = GameSession(level, tileStore = { refills[index++] })
        val result = session.playSwap(Position(1, 0), Position(1, 1))
        assertEquals(2, result.waves.size)
        assertEquals(1, result.waves[0].multiplier)
        assertEquals(2, result.waves[1].multiplier)
        assertEquals(3, result.waves[0].removed.size)
        assertEquals(3, result.waves[1].removed.size)
        assertEquals(180, session.score)
    }

    @Test
    fun `defeat arrive lorsque le dernier coup est depense sans objectif atteint`() {
        val level = Level(
            "[A, B, A]\n[B, A, C]\n[C, B, A]",
            objectives = listOf(TileObjective(Tile.C, 99)),
            initialMoves = 1
        )
        val refills = listOf(Tile.E, Tile.D, Tile.E)
        var index = 0
        val session = GameSession(level, tileStore = { refills[index++] })
        val result = session.playSwap(Position(1, 0), Position(1, 1))
        assertTrue(result.accepted)
        assertEquals(0, session.remainingMoves)
        assertEquals(GameState.LOST, session.state)
    }

    @Test
    fun `melanger retire les alignements et recommencer restaure le niveau`() {
        val level = Level("[A,B,C]\n[C,D,E]\n[E,A,B]", initialMoves = 2)
        val session = GameSession(level, randomTile = { Tile.A })
        session.shuffle()
        assertTrue(GameMechanics(level.field).listMatchLines().isEmpty())
        assertEquals(2, session.remainingMoves)
        session.restart()
        assertEquals("[A, B, C]\n[C, D, E]\n[E, A, B]", level.field.toString())
    }
}

private inline fun assertFailsWithIllegalArgument(block: () -> Unit) {
    try {
        block()
    } catch (_: IllegalArgumentException) {
        return
    }
    throw AssertionError("Une IllegalArgumentException était attendue.")
}
