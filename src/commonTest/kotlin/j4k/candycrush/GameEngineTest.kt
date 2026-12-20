package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Level2
import j4k.candycrush.model.StandardLevel
import j4k.candycrush.model.Tile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests unitaires déterministes pour [GameEngine] (score, multiplicateur, réactions en chaîne,
 * mélange, redémarrage, victoire et défaite).
 */
class GameEngineTest {

    @Test
    fun testScoreSingleAndMultiAlignmentMultiplier() {
        // Échange en L/T formant à la fois un alignement horizontal et vertical -> multiplicateur x2 dès la vague 1
        val grid = """
            [D, E, A, D, E]
            [E, D, A, E, D]
            [A, A, B, D, E]
            [D, E, A, E, D]
            [E, D, B, D, E]
        """.trimIndent()
        val level = Level(
            levelData = grid,
            reserveData = null,
            maxMoves = 10,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 10)),
            randomTileProvider = cyclingTiles(Tile.C, Tile.D, Tile.E, Tile.B)
        )
        val engine = GameEngine(level, cyclingTiles(Tile.C, Tile.D, Tile.E, Tile.B))

        // Échange invalide : aucun changement sur la grille, le score ou les coups
        val snapshotBeforeInvalid = engine.field.toString()
        val invalidResult = engine.playMove(Position(0, 0), Position(1, 0))
        assertFalse(invalidResult.valid)
        assertEquals(10, engine.movesLeft)
        assertEquals(0, engine.score)
        assertEquals(snapshotBeforeInvalid, engine.field.toString())

        // Échanger (2, 2)=B et (2, 3)=A met A en (2, 2) -> horizontal (0..2, 2) + vertical (2, 0..2) = 5 bonbons uniques
        val result = engine.playMove(Position(2, 2), Position(2, 3))
        assertTrue(result.valid)
        assertEquals(9, engine.movesLeft)
        assertEquals(2, result.waves.first().multiplier)
        assertEquals(5, result.waves.first().removedCells.size)
        // 5 * 20 * 2 = 200 points pour la vague 1
        assertEquals(200, result.waves.first().pointsEarned)
        assertEquals(5, engine.remainingObjective(Tile.A))
    }

    @Test
    fun testChainReactionWaveMultiplierAndDeterministicReserve() {
        // Vague 1 : (0..2, 2) sont C, B, C -> échange (1, 1)=C et (1, 2)=B -> supprime C,C,C en ligne 2 (x1, 3*20=60 pts)
        // Après chute : colonne 0 a A,D en bas et reçoit reserve[0]=A ; colonne 1 reçoit reserve[1]=A ; colonne 2 reçoit reserve[2]=A
        // Vague 2 (réaction en chaîne) : ligne 0 forme A,A,A -> x2, 3*20*2 = 120 pts ! Total = 180 pts.
        val grid = """
            [D, E, D]
            [E, C, E]
            [C, B, C]
        """.trimIndent()
        val reserve = """
            [A, A, A]
        """.trimIndent()
        val deterministicTail = cyclingTiles(Tile.D, Tile.E, Tile.B)
        val level = Level(
            levelData = grid,
            reserveData = reserve,
            maxMoves = 5,
            tileObjectives = listOf(
                Level.TileObjective(Tile.C, 3),
                Level.TileObjective(Tile.A, 3)
            ),
            randomTileProvider = deterministicTail
        )
        val engine = GameEngine(level, deterministicTail)

        val result = engine.playMove(Position(1, 1), Position(1, 2))
        assertTrue(result.valid)
        assertEquals(2, result.waves.size)
        assertEquals(1, result.waves[0].multiplier)
        assertEquals(60, result.waves[0].pointsEarned)
        assertEquals(2, result.waves[1].multiplier)
        assertEquals(120, result.waves[1].pointsEarned)
        assertEquals(180, engine.score)
        assertEquals(0, engine.remainingObjective(Tile.C))
        assertEquals(0, engine.remainingObjective(Tile.A))
        assertEquals(GameEngine.GameStatus.WON, engine.status)
    }

    @Test
    fun testVictoryOnLastMoveTakesPrecedenceOverLoss() {
        val grid = """
            [A, B, A]
            [D, A, E]
        """.trimIndent()
        val tail = cyclingTiles(Tile.B, Tile.D, Tile.E)
        val level = Level(
            levelData = grid,
            reserveData = null,
            maxMoves = 1,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 3)),
            randomTileProvider = tail
        )
        val engine = GameEngine(level, tail)

        val result = engine.playMove(Position(1, 0), Position(1, 1))
        assertTrue(result.valid)
        assertEquals(0, engine.movesLeft)
        assertEquals(0, engine.remainingObjective(Tile.A))
        assertEquals(GameEngine.GameStatus.WON, engine.status)
    }

    @Test
    fun testDefeatWhenMovesReachZeroWithoutMeetingObjectives() {
        val grid = """
            [A, B, A]
            [D, A, E]
        """.trimIndent()
        val tail = cyclingTiles(Tile.B, Tile.D, Tile.E)
        val level = Level(
            levelData = grid,
            reserveData = null,
            maxMoves = 1,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 10)),
            randomTileProvider = tail
        )
        val engine = GameEngine(level, tail)

        val result = engine.playMove(Position(1, 0), Position(1, 1))
        assertTrue(result.valid)
        assertEquals(0, engine.movesLeft)
        assertEquals(7, engine.remainingObjective(Tile.A))
        assertEquals(GameEngine.GameStatus.LOST, engine.status)

        // Aucun nouveau coup possible après la défaite
        val afterLoss = engine.playMove(Position(0, 0), Position(1, 0))
        assertFalse(afterLoss.valid)
    }

    @Test
    fun testShuffleProducesNoAlignmentsAndResetsCounters() {
        val grid = """
            [A, B, A, D, E]
            [D, A, E, C, B]
            [C, D, E, A, B]
            [E, C, B, D, A]
        """.trimIndent()
        val sequence = cyclingTiles(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E)
        val level = Level(
            levelData = grid,
            reserveData = null,
            maxMoves = 10,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 3)),
            randomTileProvider = sequence
        )
        val engine = GameEngine(level, sequence)

        engine.playMove(Position(1, 0), Position(1, 1))
        assertTrue(engine.score > 0)
        assertEquals(9, engine.movesLeft)

        engine.shuffle()
        assertEquals(0, engine.score)
        assertEquals(10, engine.movesLeft)
        assertEquals(3, engine.remainingObjective(Tile.A))
        assertEquals(GameEngine.GameStatus.PLAYING, engine.status)

        for (r in 0 until engine.field.rowSize) {
            for (c in 0 until engine.field.columnsSize) {
                assertFalse(engine.mechanics.isInRowWithThree(Position(c, r)))
            }
        }
    }

    @Test
    fun testRestartRestoresInitialGridAndReserve() {
        val grid = """
            [A, B, A]
            [D, A, E]
        """.trimIndent()
        val reserve = """
            [C, C, C]
        """.trimIndent()
        val level = Level(
            levelData = grid,
            reserveData = reserve,
            maxMoves = 5,
            tileObjectives = listOf(Level.TileObjective(Tile.A, 3))
        )
        val engine = GameEngine(level)

        engine.playMove(Position(1, 0), Position(1, 1))
        assertEquals(GameEngine.GameStatus.WON, engine.status)

        engine.restart()
        assertEquals(GameEngine.GameStatus.PLAYING, engine.status)
        assertEquals(5, engine.movesLeft)
        assertEquals(0, engine.score)
        assertEquals(3, engine.remainingObjective(Tile.A))
        assertEquals("[A, B, A]\n[D, A, E]", engine.field.toString())
        assertEquals("[C, C, C]", engine.level.reserve.toString())
    }

    @Test
    fun testLevelProgressionWinNextAndReplayCurrentLevel() {
        val tail = cyclingTiles(Tile.C, Tile.D)
        val level1Factory = {
            Level(
                levelData = "[A, B, A]\n[D, A, E]",
                reserveData = null,
                maxMoves = 2,
                tileObjectives = listOf(Level.TileObjective(Tile.A, 3)),
                randomTileProvider = tail
            )
        }
        val level2Factory = {
            Level(
                levelData = "[B, E, B, D]\n[C, B, C, E]",
                reserveData = "[E, E, E, E]",
                maxMoves = 4,
                tileObjectives = listOf(Level.TileObjective(Tile.B, 3)),
                randomTileProvider = tail
            )
        }

        val engine = GameEngine(listOf(level1Factory, level2Factory), tail)
        assertEquals(1, engine.currentLevelNumber)
        assertTrue(engine.hasNextLevel)
        assertFalse(engine.canAdvanceToNextLevel())

        // Victoire sur le niveau 1 -> bouton « Suivant » disponible
        val win1 = engine.playMove(Position(1, 0), Position(1, 1))
        assertTrue(win1.valid)
        assertEquals(GameEngine.GameStatus.WON, engine.status)
        assertTrue(engine.canAdvanceToNextLevel())

        // « Suivant » charge le niveau 2 et réinitialise score/coups/objectifs
        assertTrue(engine.loadNextLevel())
        assertEquals(2, engine.currentLevelNumber)
        assertFalse(engine.hasNextLevel)
        assertFalse(engine.canAdvanceToNextLevel())
        assertEquals(GameEngine.GameStatus.PLAYING, engine.status)
        assertEquals(4, engine.movesLeft)
        assertEquals(0, engine.score)
        assertEquals(3, engine.remainingObjective(Tile.B))

        // Victoire sur le niveau 2 -> pas de niveau suivant
        val win2 = engine.playMove(Position(1, 0), Position(1, 1))
        assertTrue(win2.valid)
        assertEquals(GameEngine.GameStatus.WON, engine.status)
        assertFalse(engine.canAdvanceToNextLevel())
        assertFalse(engine.loadNextLevel())

        // « Rejouer » recommence bien le niveau 2 en cours (pas le niveau 1)
        engine.restart()
        assertEquals(2, engine.currentLevelNumber)
        assertEquals(GameEngine.GameStatus.PLAYING, engine.status)
        assertEquals(4, engine.movesLeft)
        assertEquals(0, engine.score)
        assertEquals(3, engine.remainingObjective(Tile.B))
        assertEquals("[B, E, B, D]\n[C, B, C, E]", engine.field.toString())
        assertEquals("[E, E, E, E]", engine.level.reserve.toString())
    }

    @Test
    fun testDefaultEngineTransitionsFromStandardLevelToLevel2() {
        val sequence = cyclingTiles(Tile.A, Tile.B, Tile.C, Tile.D, Tile.E)
        val engine = GameEngine(randomTileProvider = sequence)

        assertEquals(1, engine.currentLevelNumber)
        assertEquals(StandardLevel.COLUMNS, engine.field.columnsSize)
        assertEquals(StandardLevel.ROWS, engine.field.rowSize)
        assertEquals(StandardLevel.MAX_MOVES, engine.movesLeft)
        assertTrue(engine.hasNextLevel)

        assertTrue(engine.loadNextLevel())
        assertEquals(2, engine.currentLevelNumber)
        assertEquals(Level2.COLUMNS, engine.field.columnsSize)
        assertEquals(Level2.ROWS, engine.field.rowSize)
        assertEquals(Level2.MAX_MOVES, engine.movesLeft)
        assertEquals(15, engine.remainingObjective(Tile.B))
        assertEquals(15, engine.remainingObjective(Tile.E))
        assertFalse(engine.hasNextLevel)

        // Mélanger sur le niveau 2 conserve la grille 6x8 et réinitialise les compteurs du niveau 2
        engine.shuffle()
        assertEquals(6, engine.field.columnsSize)
        assertEquals(8, engine.field.rowSize)
        assertEquals(30, engine.movesLeft)
        assertEquals(15, engine.remainingObjective(Tile.B))
        assertEquals(15, engine.remainingObjective(Tile.E))
        for (r in 0 until engine.field.rowSize) {
            for (c in 0 until engine.field.columnsSize) {
                assertFalse(engine.mechanics.isInRowWithThree(Position(c, r)))
            }
        }
    }

    private fun cyclingTiles(vararg pattern: Tile): () -> Tile {
        var index = 0
        return {
            val next = pattern[index % pattern.size]
            index++
            next
        }
    }
}
