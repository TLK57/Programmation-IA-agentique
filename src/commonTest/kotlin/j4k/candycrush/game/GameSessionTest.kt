package j4k.candycrush.game

import j4k.candycrush.GameMechanics
import j4k.candycrush.cycleOf
import j4k.candycrush.model.DefaultLevel
import j4k.candycrush.model.Level
import j4k.candycrush.model.SecondLevel
import j4k.candycrush.model.Tile
import j4k.candycrush.pos
import j4k.candycrush.sequenceOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameSessionTest {

    /** Échanger (2,2) et (3,2) forme `A A A` sur la ligne du bas : une seule vague de 3 bonbons. */
    private val simpleGrid = """
        [B, C, D, E]
        [C, D, E, B]
        [A, A, B, A]
    """.trimIndent()

    /** Échanger (1,2) et (1,3) forme une croix de 5 bonbons A (une ligne et une colonne). */
    private val crossGrid = """
        [B, A, C, D]
        [C, A, D, E]
        [A, D, A, B]
        [E, A, B, C]
    """.trimIndent()

    private fun session(
        grid: String,
        tiles: () -> (() -> Tile),
        maxMoves: Int = 10,
        objectives: List<Level.TileObjective> = listOf(Level.TileObjective(Tile.E, 99)),
    ) = GameSession(levelFactory = { Level(grid, null, maxMoves, objectives, tiles()) })

    // --- Score et multiplicateur ---

    @Test
    fun singleAlignmentGivesOneWaveAtMultiplierOne() {
        val game = session(simpleGrid, { sequenceOf(Tile.A, Tile.A, Tile.C) })
        val result = game.playMove(pos(2, 2), pos(3, 2))
        assertTrue(result.accepted)
        assertEquals(listOf(1), result.waves.map { it.multiplier })
        assertEquals(3 * 20, result.points)
        assertEquals(60, game.score)
        assertEquals("[A, A, C, E]\n[B, C, D, B]\n[C, D, E, B]", game.field.toString())
    }

    @Test
    fun crossAlignmentCountsEachCandyOnceWithMultiplierTwo() {
        val game = session(crossGrid, { sequenceOf(Tile.A, Tile.E, Tile.C, Tile.B, Tile.A) })
        val result = game.playMove(pos(1, 2), pos(1, 3))
        assertEquals(1, result.waves.size)
        val wave = result.waves.single()
        assertEquals(5, wave.removed.size)
        assertEquals(2, wave.multiplier)
        assertEquals(5 * 20 * 2, game.score)
        assertEquals(5, game.collectedCount(Tile.A))
        assertTrue(GameMechanics(game.field).findAllAlignedPositions().isEmpty())
    }

    @Test
    fun chainReactionsIncreaseMultiplierWaveAfterWave() {
        val game = session(simpleGrid, { sequenceOf(Tile.D, Tile.D, Tile.D, Tile.D, Tile.D, Tile.D, Tile.A, Tile.B, Tile.C) })
        val result = game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(listOf(1, 2, 3), result.waves.map { it.multiplier })
        assertEquals(listOf(60, 120, 180), result.waves.map { it.points })
        assertEquals(360, game.score)
        assertEquals(6, game.collectedCount(Tile.D))
    }

    @Test
    fun multiplierRestartsAtEachMove() {
        val game = session(simpleGrid, { cycleOf(Tile.D, Tile.D, Tile.D, Tile.A, Tile.B, Tile.C) })
        val first = game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(listOf(1, 2), first.waves.map { it.multiplier })
        // Grille obtenue : [A, B, C, E] / [B, C, D, B] / [C, D, E, B] ; on prépare un coup simple sur la ligne du haut.
        game.field[2, 0] = Tile.B
        val second = game.playMove(pos(3, 0), pos(3, 1))
        assertTrue(second.accepted)
        assertEquals(1, second.waves.first().multiplier)
    }

    @Test
    fun scoreRulesComputePoints() {
        assertEquals(60, ScoreRules.wavePoints(removedCount = 3, multiplier = 1))
        assertEquals(240, ScoreRules.wavePoints(removedCount = 4, multiplier = 3))
        assertEquals(1, ScoreRules.firstWaveMultiplier(1))
        assertEquals(2, ScoreRules.firstWaveMultiplier(2))
    }

    // --- Coups ---

    @Test
    fun rejectedSwapChangesNothing() {
        val game = session(simpleGrid, { sequenceOf() })
        val before = game.field.toString()
        val result = game.playMove(pos(0, 0), pos(1, 0))
        assertFalse(result.accepted)
        assertTrue(result.waves.isEmpty())
        assertEquals(before, game.field.toString())
        assertEquals(10, game.movesLeft)
        assertEquals(0, game.score)
    }

    @Test
    fun validSwapUsesOneMove() {
        val game = session(simpleGrid, { sequenceOf(Tile.A, Tile.A, Tile.C) })
        game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(9, game.movesLeft)
    }

    @Test
    fun objectivesCountRemovedCandiesAndNeverGoBelowZero() {
        val objective = Level.TileObjective(Tile.A, 2)
        val game = session(simpleGrid, { sequenceOf(Tile.A, Tile.A, Tile.C) }, objectives = listOf(objective, Level.TileObjective(Tile.E, 5)))
        game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(3, game.collectedCount(Tile.A))
        assertEquals(0, game.remaining(objective))
    }

    // --- Fin de niveau ---

    @Test
    fun victoryWhenAllObjectivesReached() {
        val game = session(simpleGrid, { sequenceOf(Tile.A, Tile.A, Tile.C) }, objectives = listOf(Level.TileObjective(Tile.A, 3)))
        val result = game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(GameStatus.WON, result.status)
        assertEquals(GameStatus.WON, game.status)
    }

    @Test
    fun victoryWinsOverDefeatOnLastMove() {
        val game = session(simpleGrid, { sequenceOf(Tile.A, Tile.A, Tile.C) }, maxMoves = 1, objectives = listOf(Level.TileObjective(Tile.A, 3)))
        game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(0, game.movesLeft)
        assertEquals(GameStatus.WON, game.status)
    }

    @Test
    fun defeatWhenNoMovesLeftAndObjectivesNotReached() {
        val game = session(simpleGrid, { sequenceOf(Tile.A, Tile.A, Tile.C) }, maxMoves = 1, objectives = listOf(Level.TileObjective(Tile.A, 18)))
        val result = game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(GameStatus.LOST, result.status)
        assertEquals(GameStatus.LOST, game.status)
        assertEquals(0, game.movesLeft)
    }

    @Test
    fun gameKeepsPlayingWhileMovesRemainAndObjectivesNotReached() {
        val game = session(simpleGrid, { sequenceOf(Tile.A, Tile.A, Tile.C) }, maxMoves = 2, objectives = listOf(Level.TileObjective(Tile.A, 18)))
        assertEquals(GameStatus.PLAYING, game.playMove(pos(2, 2), pos(3, 2)).status)
    }

    @Test
    fun noMoveIsAcceptedOnceTheGameIsOver() {
        val game = session(simpleGrid, { cycleOf(Tile.A, Tile.A, Tile.C) }, maxMoves = 1, objectives = listOf(Level.TileObjective(Tile.A, 18)))
        game.playMove(pos(2, 2), pos(3, 2))
        // Grille obtenue : [A, A, C, E] / [B, C, D, B] / [C, D, E, B] ; l'échange suivant serait valide.
        game.field[2, 1] = Tile.A
        assertTrue(GameMechanics(game.field).isSwapAllowed(pos(2, 0), pos(2, 1)))
        val result = game.playMove(pos(2, 0), pos(2, 1))
        assertFalse(result.accepted)
        assertEquals(0, game.movesLeft)
    }

    // --- Rejouer et mélanger ---

    @Test
    fun restartReloadsOriginalLevelAndResetsCounters() {
        val game = GameSession(levelFactory = { DefaultLevel.create(cycleOf(Tile.B, Tile.D)) })
        val original = game.field.toString()
        val originalReserve = game.level.reserve.toString()
        game.playMove(pos(2, 3), pos(2, 4))
        game.restart()
        assertEquals(original, game.field.toString())
        assertEquals(originalReserve, game.level.reserve.toString())
        assertEquals(0, game.score)
        assertEquals(42, game.movesLeft)
        assertEquals(0, game.collectedCount(Tile.A))
        assertEquals(GameStatus.PLAYING, game.status)
    }

    @Test
    fun shuffleGivesFullGridWithoutAlignmentAndResetsCounters() {
        val game = GameSession(randomTile = cycleOf(Tile.A, Tile.A, Tile.A, Tile.B, Tile.B, Tile.C))
        game.playMove(pos(2, 3), pos(2, 4))
        game.shuffle()
        assertTrue(game.field.positions().all { game.field[it].isTile() })
        assertTrue(GameMechanics(game.field).findAllAlignedPositions().isEmpty())
        assertEquals(0, game.score)
        assertEquals(42, game.movesLeft)
        assertEquals(DefaultLevel.OBJECTIVES, game.objectives)
        assertTrue(game.objectives.all { game.remaining(it) == it.goal })
    }

    @Test
    fun defaultLevelStartsWithSpecifiedCounters() {
        val game = GameSession()
        assertEquals(42, game.movesLeft)
        assertEquals(0, game.score)
        assertEquals(listOf(18, 22), game.objectives.map { game.remaining(it) })
        assertEquals(DefaultLevel.GRID.replace(",", ", "), game.field.toString())
    }

    // --- Enchaînement des niveaux ---

    /** Partie à deux niveaux : un premier niveau gagné en un coup, puis le vrai niveau 2. */
    private fun twoLevelSession(firstObjectiveGoal: Int = 3, maxMoves: Int = 10) = GameSession(
        levelFactories = listOf(
            { Level(simpleGrid, null, maxMoves, listOf(Level.TileObjective(Tile.A, firstObjectiveGoal)), cycleOf(Tile.A, Tile.A, Tile.C)) },
            { SecondLevel.create(cycleOf(Tile.B, Tile.D)) },
        ),
    )

    @Test
    fun defaultGameStartsAtLevelOneWithANextLevel() {
        val game = GameSession()
        assertEquals(0, game.levelIndex)
        assertTrue(game.hasNextLevel)
        assertFalse(game.canGoToNextLevel)
    }

    @Test
    fun nextLevelIsRefusedWhilePlaying() {
        val game = twoLevelSession()
        assertFalse(game.nextLevel())
        assertEquals(0, game.levelIndex)
        assertEquals(simpleGrid, game.field.toString())
    }

    @Test
    fun nextLevelIsRefusedAfterDefeat() {
        val game = twoLevelSession(firstObjectiveGoal = 18, maxMoves = 1)
        game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(GameStatus.LOST, game.status)
        assertFalse(game.canGoToNextLevel)
        assertFalse(game.nextLevel())
        assertEquals(0, game.levelIndex)
    }

    @Test
    fun winningFirstLevelAllowsLoadingSecondLevelWithFreshCounters() {
        val game = twoLevelSession()
        game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(GameStatus.WON, game.status)
        assertTrue(game.canGoToNextLevel)

        assertTrue(game.nextLevel())

        assertEquals(1, game.levelIndex)
        assertEquals(SecondLevel.GRID.replace(",", ", "), game.field.toString())
        assertEquals(6, game.field.columnsSize)
        assertEquals(8, game.field.rowSize)
        assertEquals(30, game.movesLeft)
        assertEquals(0, game.score)
        assertEquals(GameStatus.PLAYING, game.status)
        assertEquals(SecondLevel.OBJECTIVES, game.objectives)
        assertEquals(listOf(15, 15), game.objectives.map { game.remaining(it) })
        assertEquals(0, game.collectedCount(Tile.A))
    }

    @Test
    fun lastLevelOffersNoNextLevelEvenWhenWon() {
        val game = GameSession(
            levelFactories = listOf(
                { Level(simpleGrid, null, 10, listOf(Level.TileObjective(Tile.A, 3)), cycleOf(Tile.A, Tile.A, Tile.C)) },
                { Level(simpleGrid, null, 10, listOf(Level.TileObjective(Tile.A, 3)), cycleOf(Tile.A, Tile.A, Tile.C)) },
            ),
        )
        game.playMove(pos(2, 2), pos(3, 2))
        assertTrue(game.nextLevel())
        game.playMove(pos(2, 2), pos(3, 2))
        assertEquals(GameStatus.WON, game.status)
        assertFalse(game.hasNextLevel)
        assertFalse(game.canGoToNextLevel)
        assertFalse(game.nextLevel())
        assertEquals(1, game.levelIndex)
    }

    @Test
    fun restartOnSecondLevelReloadsSecondLevel() {
        val game = twoLevelSession()
        game.playMove(pos(2, 2), pos(3, 2))
        game.nextLevel()
        val original = game.field.toString()
        val originalReserve = game.level.reserve.toString()
        // Premier échange valide de la grille du niveau 2.
        val move = game.field.positions().flatMap { p -> listOf(p to pos(p.column + 1, p.row), p to pos(p.column, p.row + 1)) }
            .first { (a, b) -> GameMechanics(game.field).isSwapAllowed(a, b) }
        assertTrue(game.playMove(move.first, move.second).accepted)
        assertEquals(29, game.movesLeft)

        game.restart()

        assertEquals(1, game.levelIndex)
        assertEquals(original, game.field.toString())
        assertEquals(originalReserve, game.level.reserve.toString())
        assertEquals(30, game.movesLeft)
        assertEquals(0, game.score)
        assertEquals(SecondLevel.OBJECTIVES, game.objectives)
    }

    @Test
    fun shuffleOnSecondLevelKeepsItsDimensionsAndCounters() {
        val game = GameSession(
            levelFactories = listOf(
                { Level(simpleGrid, null, 10, listOf(Level.TileObjective(Tile.A, 3)), cycleOf(Tile.A, Tile.A, Tile.C)) },
                { SecondLevel.create() },
            ),
            randomTile = cycleOf(Tile.A, Tile.A, Tile.A, Tile.B, Tile.B, Tile.C),
        )
        game.playMove(pos(2, 2), pos(3, 2))
        game.nextLevel()
        game.shuffle()
        assertEquals(1, game.levelIndex)
        assertEquals(6, game.field.columnsSize)
        assertEquals(8, game.field.rowSize)
        assertTrue(GameMechanics(game.field).findAllAlignedPositions().isEmpty())
        assertEquals(30, game.movesLeft)
        assertEquals(SecondLevel.OBJECTIVES, game.objectives)
    }
}
