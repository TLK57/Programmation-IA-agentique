package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/**
 * Gère l'état complet d'une partie de façon purement logique et testable sans affichage (EQ-06) :
 * score, multiplicateur, objectifs, coups restants, réactions en chaîne, victoire et défaite.
 */
class GameSession(
    private var levelFactory: () -> Level = { Level.defaultLevel() }
) {
    /** Statut courant de la partie. */
    enum class Status {
        PLAYING,
        WON,
        LOST
    }

    /** Résultat détaillé d'une vague (suppression, chute, insertion) pour piloter les animations et l'audio. */
    data class WaveResult(
        val waveNumber: Int,
        val multiplier: Int,
        val removedCells: List<TileCell>,
        val pointsEarned: Int,
        val dropMoves: List<GameMechanics.Move>,
        val insertMoves: List<GameMechanics.InsertMove>
    )

    /** Résultat complet d'une tentative d'échange par le joueur. */
    sealed class SwapOutcome {
        /** Geste ignoré (hors grille, non voisin, partie terminée). */
        object Ignored : SwapOutcome()

        /** Échange refusé (aucun alignement formé). */
        data class Invalid(val a: Position, val b: Position) : SwapOutcome()

        /** Échange valide contenant toutes les vagues successives jusqu'à stabilisation de la grille. */
        data class Valid(
            val a: Position,
            val b: Position,
            val waves: List<WaveResult>,
            val statusAfter: Status
        ) : SwapOutcome()
    }

    var level: Level = levelFactory()
        private set

    var mechanics: GameMechanics = GameMechanics(level.field)
        private set

    var score: Int = 0
        private set

    var remainingMoves: Int = level.maxMoves
        private set

    var lastMultiplier: Int = 1
        private set

    var status: Status = Status.PLAYING
        private set

    private val collectedByType: MutableMap<Tile, Int> = mutableMapOf()

    /** Renvoie la grille active. */
    val field: GameField
        get() = level.field

    /** Renvoie le nombre de bonbons restant à collecter pour [tile] (jamais inférieur à 0). */
    fun getRemainingObjective(tile: Tile): Int {
        val objective = level.tileObjectives.firstOrNull { it.tile == tile } ?: return 0
        val collected = collectedByType[tile] ?: 0
        return (objective.goal - collected).coerceAtLeast(0)
    }

    /** Vérifie si tous les objectifs du niveau sont atteints (collecté >= objectif). */
    fun areAllObjectivesMet(): Boolean =
        level.tileObjectives.all { (collectedByType[it.tile] ?: 0) >= it.goal }

    /**
     * Tente de jouer un échange entre [a] et [b] et résout l'ensemble des vagues de réactions en chaîne.
     */
    fun performSwap(a: Position, b: Position): SwapOutcome {
        if (status != Status.PLAYING) return SwapOutcome.Ignored
        if (!field[a].isTile() || !field[b].isTile()) return SwapOutcome.Ignored

        val dCol = kotlin.math.abs(a.column - b.column)
        val dRow = kotlin.math.abs(a.row - b.row)
        if (dCol + dRow != 1) return SwapOutcome.Ignored

        if (!mechanics.isSwapAllowed(a, b)) {
            return SwapOutcome.Invalid(a, b)
        }

        remainingMoves = (remainingMoves - 1).coerceAtLeast(0)
        mechanics.swapTiles(a, b)

        val waves = mutableListOf<WaveResult>()

        val connectedA = mechanics.getConnectedTiles(a)
        val connectedB = mechanics.getConnectedTiles(b)
        val distinctLinesCount = countDistinctLines(a, b)
        val initialMultiplier = if (distinctLinesCount >= 2) 2 else 1

        val uniqueWave1Cells = (connectedA + connectedB).distinctBy { it.position }
        waves.add(executeWave(waveNumber = 1, multiplier = initialMultiplier, cellsToRemove = uniqueWave1Cells))

        var currentWave = 2
        var currentMultiplier = initialMultiplier + 1
        while (true) {
            val chainCells = findAllMatchedCellsOnBoard()
            if (chainCells.isEmpty()) break
            waves.add(executeWave(waveNumber = currentWave, multiplier = currentMultiplier, cellsToRemove = chainCells))
            currentWave++
            currentMultiplier++
        }

        lastMultiplier = waves.last().multiplier

        status = when {
            areAllObjectivesMet() -> Status.WON
            remainingMoves <= 0 -> Status.LOST
            else -> Status.PLAYING
        }

        return SwapOutcome.Valid(a, b, waves, status)
    }

    /** Recommence le niveau d'origine à zéro (EF-31). */
    fun restartLevel() {
        level = levelFactory()
        mechanics = GameMechanics(level.field)
        resetCounters()
    }

    /**
     * Génère une nouvelle grille aléatoire sans aucun alignement initial et remet les compteurs à zéro (EF-32).
     */
    fun shuffleNewGrid(tileProvider: () -> Tile = { Tile.randomTile() }) {
        val cols = field.columnsSize
        val rows = field.rowSize
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                var candidate: Tile
                do {
                    candidate = tileProvider()
                    val sameLeft = c >= 2 && field[c - 1, r] == candidate && field[c - 2, r] == candidate
                    val sameTop = r >= 2 && field[c, r - 1] == candidate && field[c, r - 2] == candidate
                } while (sameLeft || sameTop)
                field[c, r] = candidate
            }
        }
        resetCounters()
    }

    private fun resetCounters() {
        score = 0
        remainingMoves = level.maxMoves
        lastMultiplier = 1
        status = Status.PLAYING
        collectedByType.clear()
    }

    private fun executeWave(waveNumber: Int, multiplier: Int, cellsToRemove: List<TileCell>): WaveResult {
        val uniqueCells = cellsToRemove.distinctBy { it.position }
        for (cell in uniqueCells) {
            if (cell.tile.isTile()) {
                collectedByType[cell.tile] = (collectedByType[cell.tile] ?: 0) + 1
            }
            mechanics.removeTile(cell.position)
        }

        val points = uniqueCells.size * POINTS_PER_TILE * multiplier
        score += points

        val drops = mechanics.dropAllToGround()
        val inserts = mechanics.getNewTileMoves { col -> level.getNextTile(col) }
        mechanics.insert(inserts)

        return WaveResult(
            waveNumber = waveNumber,
            multiplier = multiplier,
            removedCells = uniqueCells,
            pointsEarned = points,
            dropMoves = drops,
            insertMoves = inserts
        )
    }

    private fun countDistinctLines(a: Position, b: Position): Int {
        val lines = mutableSetOf<String>()
        for (pos in listOf(a, b)) {
            val h = mechanics.getHorizontalSurroundings(pos)
            if (h.size >= GameMechanics.MIN_MATCH_LENGTH) {
                lines.add("H:${pos.row}:${h.first().position.column}")
            }
            val v = mechanics.getVerticalSurroundings(pos)
            if (v.size >= GameMechanics.MIN_MATCH_LENGTH) {
                lines.add("V:${pos.column}:${v.first().position.row}")
            }
        }
        return lines.size
    }

    private fun findAllMatchedCellsOnBoard(): List<TileCell> {
        val matched = linkedMapOf<Position, TileCell>()
        for (r in 0 until field.rowSize) {
            for (c in 0 until field.columnsSize) {
                val pos = Position(c, r)
                if (mechanics.isInRowWithThree(pos)) {
                    matched[pos] = field.getTileCell(pos)
                }
            }
        }
        return matched.values.toList()
    }

    companion object {
        const val POINTS_PER_TILE = 20
    }
}
