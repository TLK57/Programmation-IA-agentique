package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.LevelCatalog
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/**
 * Gère le déroulement complet d'une partie (coups, vagues de réactions en chaîne,
 * score, multiplicateur, objectifs et condition de victoire ou défaite) indépendamment de l'affichage.
 */
class GameEngine(
    private val levelFactories: List<() -> Level>,
    private val randomTileProvider: () -> Tile = { Tile.randomTile() }
) {
    /** Crée un moteur initialisé avec la suite officielle des niveaux (niveau 1 puis niveau 2). */
    constructor(
        randomTileProvider: () -> Tile = { Tile.randomTile() }
    ) : this(
        levelFactories = LevelCatalog.defaultLevels(randomTileProvider),
        randomTileProvider = randomTileProvider
    )

    /** Crée un moteur initialisé avec une fabrique unique [levelFactory]. */
    constructor(
        levelFactory: () -> Level,
        randomTileProvider: () -> Tile = { Tile.randomTile() }
    ) : this(
        levelFactories = listOf(levelFactory),
        randomTileProvider = randomTileProvider
    )

    /** Crée un moteur initialisé avec le niveau fourni [initialLevel]. */
    constructor(
        initialLevel: Level,
        randomTileProvider: () -> Tile = { Tile.randomTile() }
    ) : this(
        levelFactories = listOf(createLevelCopyFactory(initialLevel, randomTileProvider)),
        randomTileProvider = randomTileProvider
    )

    init {
        require(levelFactories.isNotEmpty()) { "Au moins un niveau doit être fourni" }
    }

    /** État global de la partie. */
    enum class GameStatus {
        PLAYING,
        WON,
        LOST
    }

    /**
     * Décrit le résultat d'une vague (« suppression -> chute -> remplissage »).
     */
    data class WaveResult(
        val waveNumber: Int,
        val multiplier: Int,
        val removedCells: List<TileCell>,
        val pointsEarned: Int,
        val drops: List<GameMechanics.Move>,
        val insertions: List<GameMechanics.InsertMove>,
        val popupPosition: Position
    )

    /**
     * Décrit le résultat complet d'un coup joué, incluant toutes ses vagues.
     */
    data class MoveResult(
        val valid: Boolean,
        val waves: List<WaveResult>,
        val totalPointsEarned: Int,
        val status: GameStatus
    )

    var currentLevelIndex: Int = 0
        private set

    /** Numéro (1-based) du niveau en cours. */
    val currentLevelNumber: Int
        get() = currentLevelIndex + 1

    /** Indique s'il existe un niveau suivant après le niveau en cours. */
    val hasNextLevel: Boolean
        get() = currentLevelIndex + 1 < levelFactories.size

    var level: Level = levelFactories[currentLevelIndex]()
        private set

    var mechanics: GameMechanics = GameMechanics(level.field)
        private set

    val field: GameField
        get() = level.field

    var score: Int = 0
        private set

    var movesLeft: Int = level.maxMoves.coerceAtLeast(0)
        private set

    var currentMultiplier: Int = 0
        private set

    var status: GameStatus = GameStatus.PLAYING
        private set

    private var currentWaveNumber: Int = 0
    private val collectedByTile: MutableMap<Tile, Int> = mutableMapOf()

    /** Retourne les objectifs définis pour le niveau courant. */
    val objectives: List<Level.TileObjective>
        get() = level.tileObjectives

    /** Retourne le nombre de bonbons de type [tile] supprimés depuis le début de la partie. */
    fun collectedCount(tile: Tile): Int = collectedByTile[tile] ?: 0

    /** Retourne le nombre de bonbons restant à collecter pour le type [tile] (jamais inférieur à 0). */
    fun remainingObjective(tile: Tile): Int {
        val objective = level.tileObjectives.firstOrNull { it.tile == tile } ?: return 0
        return (objective.goal - collectedCount(tile)).coerceAtLeast(0)
    }

    /** Indique si tous les objectifs du niveau sont atteints. */
    fun areAllObjectivesReached(): Boolean =
        level.tileObjectives.all { remainingObjective(it.tile) == 0 }

    /** Indique si l'échange entre [a] et [b] est autorisé dans l'état actuel de la partie. */
    fun isSwapAllowed(a: Position, b: Position): Boolean =
        status == GameStatus.PLAYING && mechanics.isSwapAllowed(a, b)

    /**
     * Démarre un coup entre [a] et [b] et résout la première vague.
     * Retourne `null` si l'échange est refusé ou si la partie est terminée.
     */
    fun beginMove(a: Position, b: Position): WaveResult? {
        if (!isSwapAllowed(a, b)) return null

        movesLeft = (movesLeft - 1).coerceAtLeast(0)
        mechanics.swapTiles(a, b)

        val alignmentKeys = mutableSetOf<AlignmentKey>()
        collectAlignmentKeysAt(a, alignmentKeys)
        collectAlignmentKeysAt(b, alignmentKeys)

        currentWaveNumber = 1
        currentMultiplier = if (alignmentKeys.size > 1) DOUBLE_INITIAL_MULTIPLIER else INITIAL_MULTIPLIER

        val matchedCells = (mechanics.getConnectedTiles(a) + mechanics.getConnectedTiles(b))
            .distinctBy { it.position }

        return applyWave(matchedCells)
    }

    /**
     * Recherche et résout la prochaine vague de réaction en chaîne sur la grille entière.
     * Retourne `null` lorsque la grille est stable et met à jour [status].
     */
    fun resolveNextChainWave(): WaveResult? {
        val matchedCells = findAllGridAlignments()
        if (matchedCells.isEmpty()) {
            currentMultiplier = 0
            currentWaveNumber = 0
            updateGameStatus()
            return null
        }

        currentWaveNumber += 1
        currentMultiplier += 1
        return applyWave(matchedCells)
    }

    /**
     * Joue un coup complet entre [a] et [b], enchaînant toutes les réactions en chaîne
     * jusqu'à stabilisation de la grille et vérification de la fin de partie.
     */
    fun playMove(a: Position, b: Position): MoveResult {
        val firstWave = beginMove(a, b)
            ?: return MoveResult(valid = false, waves = emptyList(), totalPointsEarned = 0, status = status)

        val waves = mutableListOf(firstWave)
        while (true) {
            val nextWave = resolveNextChainWave() ?: break
            waves.add(nextWave)
        }

        val totalPoints = waves.sumOf { it.pointsEarned }
        return MoveResult(valid = true, waves = waves, totalPointsEarned = totalPoints, status = status)
    }

    /** Indique si le joueur a gagné le niveau en cours et peut passer au niveau suivant. */
    fun canAdvanceToNextLevel(): Boolean =
        status == GameStatus.WON && hasNextLevel

    /**
     * Charge le niveau suivant s'il existe et réinitialise l'état de la partie.
     * Retourne `true` si le changement de niveau a été effectué, `false` sinon.
     */
    fun loadNextLevel(): Boolean {
        if (!hasNextLevel) return false
        currentLevelIndex += 1
        restart()
        return true
    }

    /**
     * Recharge le niveau en cours (grille et réserve de départ) et remet tous les compteurs à zéro.
     */
    fun restart() {
        level = levelFactories[currentLevelIndex]()
        mechanics = GameMechanics(level.field)
        resetCounters()
    }

    /**
     * Remplit chaque case de la grille avec un bonbon tiré au hasard sans créer aucun alignement
     * et remet score, coups et objectifs à zéro.
     */
    fun shuffle() {
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                var candidate: Tile
                do {
                    candidate = randomTileProvider()
                } while (formsInitialMatch(column, row, candidate))
                field[column, row] = candidate
            }
        }
        resetCounters()
    }

    /** Vérifie et met à jour le statut de fin de niveau une fois la grille stable. */
    fun updateGameStatus() {
        status = when {
            areAllObjectivesReached() -> GameStatus.WON
            movesLeft <= 0 -> GameStatus.LOST
            else -> GameStatus.PLAYING
        }
    }

    private fun resetCounters() {
        score = 0
        movesLeft = level.maxMoves.coerceAtLeast(0)
        currentMultiplier = 0
        currentWaveNumber = 0
        collectedByTile.clear()
        status = GameStatus.PLAYING
    }

    private fun applyWave(matchedCells: List<TileCell>): WaveResult {
        for (cell in matchedCells) {
            mechanics.removeTile(cell.position)
            collectedByTile[cell.tile] = collectedCount(cell.tile) + 1
        }

        val pointsEarned = matchedCells.size * POINTS_PER_TILE * currentMultiplier
        score += pointsEarned

        val popupPosition = computePopupPosition(matchedCells)
        val drops = mechanics.dropAllToGround()
        val insertions = mechanics.getNewTileMoves { column -> level.getNextTile(column) }
        mechanics.insert(insertions)

        return WaveResult(
            waveNumber = currentWaveNumber,
            multiplier = currentMultiplier,
            removedCells = matchedCells,
            pointsEarned = pointsEarned,
            drops = drops,
            insertions = insertions,
            popupPosition = popupPosition
        )
    }

    private fun findAllGridAlignments(): List<TileCell> {
        val matched = LinkedHashMap<Position, TileCell>()
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val pos = Position(column, row)
                for (cell in mechanics.getConnectedTiles(pos)) {
                    if (cell.position !in matched) {
                        matched[cell.position] = cell
                    }
                }
            }
        }
        return matched.values.toList()
    }

    private fun collectAlignmentKeysAt(pos: Position, target: MutableSet<AlignmentKey>) {
        if (field[pos].isNotTile()) return
        val vertical = mechanics.getVerticalSurroundings(pos)
        if (vertical.size >= GameMechanics.MIN_MATCH_LENGTH) {
            target.add(
                AlignmentKey(
                    horizontal = false,
                    fixedCoord = pos.column,
                    startCoord = vertical.first().position.row,
                    endCoord = vertical.last().position.row
                )
            )
        }
        val horizontal = mechanics.getHorizontalSurroundings(pos)
        if (horizontal.size >= GameMechanics.MIN_MATCH_LENGTH) {
            target.add(
                AlignmentKey(
                    horizontal = true,
                    fixedCoord = pos.row,
                    startCoord = horizontal.first().position.column,
                    endCoord = horizontal.last().position.column
                )
            )
        }
    }

    private fun formsInitialMatch(column: Int, row: Int, candidate: Tile): Boolean {
        val horizontalMatch = column >= 2 &&
            field[column - 1, row] == candidate &&
            field[column - 2, row] == candidate
        val verticalMatch = row >= 2 &&
            field[column, row - 1] == candidate &&
            field[column, row - 2] == candidate
        return horizontalMatch || verticalMatch
    }

    private fun computePopupPosition(cells: List<TileCell>): Position {
        val sorted = cells.sortedWith(compareBy<TileCell> { it.position.row }.thenBy { it.position.column })
        return sorted[sorted.size / 2].position
    }

    private data class AlignmentKey(
        val horizontal: Boolean,
        val fixedCoord: Int,
        val startCoord: Int,
        val endCoord: Int
    )

    companion object {
        const val POINTS_PER_TILE = 20
        const val INITIAL_MULTIPLIER = 1
        const val DOUBLE_INITIAL_MULTIPLIER = 2

        private fun createLevelCopyFactory(
            sourceLevel: Level,
            randomTileProvider: () -> Tile
        ): () -> Level {
            val initialFieldStr = sourceLevel.field.toString()
            val initialReserveStr = sourceLevel.reserve?.toString()
            val maxMoves = sourceLevel.maxMoves
            val objectives = sourceLevel.tileObjectives.toList()
            return {
                Level(
                    levelData = initialFieldStr,
                    reserveData = initialReserveStr,
                    maxMoves = maxMoves,
                    tileObjectives = objectives,
                    randomTileProvider = randomTileProvider
                )
            }
        }
    }
}
