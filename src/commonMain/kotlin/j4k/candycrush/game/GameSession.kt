package j4k.candycrush.game

import j4k.candycrush.GameMechanics
import j4k.candycrush.MIN_ALIGNMENT
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.Levels
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/**
 * Une partie : le niveau en cours, le score, les coups restants et les objectifs.
 * Joue un coup complet (échange, vagues de réactions en chaîne, fin de niveau) sans aucun affichage.
 *
 * [levelFactories] crée chaque niveau dans l'ordre (appelé au chargement du niveau et à chaque « Rejouer ») ;
 * [randomTile] fournit les bonbons de « Mélanger » (injectable pour des tests déterministes).
 */
class GameSession(
    private val levelFactories: List<() -> Level> = Levels.factories(),
    private val randomTile: () -> Tile = { Tile.randomTile() },
) {
    /** Une partie d'un seul niveau, créé par [levelFactory]. */
    constructor(levelFactory: () -> Level, randomTile: () -> Tile = { Tile.randomTile() }) :
        this(listOf(levelFactory), randomTile)

    init {
        require(levelFactories.isNotEmpty()) { "Il faut au moins un niveau" }
    }

    /** Indice (à partir de 0) du niveau en cours dans la suite des niveaux. */
    var levelIndex: Int = 0
        private set

    private val levelFactory: () -> Level get() = levelFactories[levelIndex]

    /** Le niveau en cours (grille et réserve). */
    var level: Level = levelFactory()
        private set

    /** Vrai s'il existe un niveau après le niveau en cours. */
    val hasNextLevel: Boolean get() = levelIndex < levelFactories.lastIndex

    /** Vrai si le joueur peut passer au niveau suivant : il a gagné le niveau en cours et ce n'est pas le dernier. */
    val canGoToNextLevel: Boolean get() = status == GameStatus.WON && hasNextLevel

    /** La grille en cours. */
    val field: GameField get() = level.field

    /** Score total de la partie. */
    var score: Int = 0
        private set

    /** Nombre de coups restants (jamais négatif). */
    var movesLeft: Int = level.maxMoves
        private set

    /** État de la partie. */
    var status: GameStatus = GameStatus.PLAYING
        private set

    private val collected: MutableMap<Tile, Int> = mutableMapOf()

    /** Objectifs du niveau. */
    val objectives: List<Level.TileObjective> get() = level.objectives

    /** Nombre de bonbons de type [tile] supprimés depuis le début de la partie. */
    fun collectedCount(tile: Tile): Int = collected[tile] ?: 0

    /** Nombre de bonbons qu'il reste à collecter pour [objective] (jamais en dessous de 0). */
    fun remaining(objective: Level.TileObjective): Int =
        (objective.goal - collectedCount(objective.tile)).coerceAtLeast(0)

    /**
     * Joue l'échange de [from] et [to]. S'il est refusé (partie finie, cases non voisines, trou, aucun
     * alignement), rien ne change. Sinon, décompte un coup, résout toutes les vagues et vérifie la fin du niveau.
     */
    fun playMove(from: Position, to: Position): TurnResult {
        val mechanics = GameMechanics(field)
        if (status != GameStatus.PLAYING || movesLeft <= 0 || !mechanics.isSwapAllowed(from, to)) {
            return TurnResult(from, to, accepted = false, waves = emptyList(), status = status)
        }
        mechanics.swapTiles(from, to)
        movesLeft--
        val waves = resolveWaves(mechanics, from, to)
        status = computeStatus()
        return TurnResult(from, to, accepted = true, waves = waves, status = status)
    }

    private fun resolveWaves(mechanics: GameMechanics, from: Position, to: Position): List<Wave> {
        val waves = mutableListOf<Wave>()
        val firstAlignments = alignmentsThrough(mechanics, listOf(from, to))
        var multiplier = ScoreRules.firstWaveMultiplier(firstAlignments.size)
        var toRemove: Set<Position> = firstAlignments.flatten().toSet()
        while (toRemove.isNotEmpty()) {
            waves += playWave(mechanics, toRemove, multiplier)
            toRemove = mechanics.findAllAlignedPositions()
            multiplier++
        }
        return waves
    }

    private fun alignmentsThrough(mechanics: GameMechanics, positions: List<Position>): Set<Set<Position>> =
        positions.flatMap { pos ->
            listOf(mechanics.getVerticalSurroundings(pos), mechanics.getHorizontalSurroundings(pos))
        }
            .filter { run -> run.size >= MIN_ALIGNMENT && run.first().tile.isTile() }
            .map { run -> run.map { it.position }.toSet() }
            .toSet()

    private fun playWave(mechanics: GameMechanics, positions: Set<Position>, multiplier: Int): Wave {
        val removed = positions.sortedWith(compareBy({ it.row }, { it.column })).map { field.getTileCell(it) }
        removed.forEach { mechanics.removeTile(it.position) }
        collect(removed)
        val points = ScoreRules.wavePoints(removed.size, multiplier)
        score += points
        val drops = mechanics.dropAllToGround()
        val inserts = mechanics.getNewTileMoves { column -> level.getNextTile(column) }
        mechanics.insert(inserts)
        return Wave(multiplier, removed, drops, inserts, points)
    }

    private fun collect(removed: List<TileCell>) {
        removed.forEach { collected[it.tile] = collectedCount(it.tile) + 1 }
    }

    private fun computeStatus(): GameStatus = when {
        objectives.all { remaining(it) == 0 } -> GameStatus.WON
        movesLeft <= 0 -> GameStatus.LOST
        else -> GameStatus.PLAYING
    }

    /** Rejouer / Recommencer (EF-31) : recharge le niveau en cours tel qu'à l'origine et remet tous les compteurs à zéro. */
    fun restart() {
        level = levelFactory()
        resetCounters()
    }

    /**
     * Suivant : charge le niveau suivant et remet tous les compteurs à zéro.
     * Sans effet (et renvoie `false`) si le niveau en cours n'est pas gagné ou s'il est le dernier.
     */
    fun nextLevel(): Boolean {
        if (!canGoToNextLevel) return false
        levelIndex++
        restart()
        return true
    }

    /**
     * Nouvelle grille / Mélanger (EF-32) : recharge le niveau puis remplace chaque case par un bonbon au hasard,
     * en refaisant le tirage tant qu'il forme un alignement avec les voisins déjà placés.
     */
    fun shuffle() {
        level = levelFactory()
        fillWithoutAlignment(field)
        resetCounters()
    }

    private fun fillWithoutAlignment(target: GameField) {
        target.positions().forEach { pos ->
            var tile = randomTile()
            while (formsAlignment(target, pos, tile)) tile = randomTile()
            target[pos] = tile
        }
    }

    /** Vrai si [tile] posé en [pos] s'aligne avec les deux voisins de gauche ou les deux du dessus. */
    private fun formsAlignment(target: GameField, pos: Position, tile: Tile): Boolean {
        val leftRun = (1 until MIN_ALIGNMENT).all { target[pos.column - it, pos.row] == tile }
        val upRun = (1 until MIN_ALIGNMENT).all { target[pos.column, pos.row - it] == tile }
        return leftRun || upRun
    }

    private fun resetCounters() {
        score = 0
        movesLeft = level.maxMoves
        collected.clear()
        status = GameStatus.PLAYING
    }
}
