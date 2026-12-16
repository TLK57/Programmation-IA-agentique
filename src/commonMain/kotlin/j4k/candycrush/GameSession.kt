package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlin.math.abs
import kotlin.math.max

/**
 * Une partie sur un niveau : joue les coups, résout les réactions en chaîne, tient le score,
 * les coups restants, les objectifs et l'état de fin. Aucune dépendance à l'affichage (EQ-06).
 */
class GameSession(val level: Level) {

    private val mechanics = GameMechanics(level.field)
    private val collected = mutableMapOf<Tile, Int>()

    /** La grille de jeu. */
    val field: GameField get() = level.field

    /** Score total de la partie. */
    var score: Int = 0
        private set

    /** Nombre de coups restants. */
    var movesLeft: Int = level.maxMoves
        private set

    /** État de la partie, mis à jour après chaque coup une fois la grille stable (EF-27). */
    var status: GameStatus = GameStatus.Playing
        private set

    /** Nombre de bonbons de type [tile] supprimés depuis le début de la partie. */
    fun collectedCount(tile: Tile): Int = collected[tile] ?: 0

    /** Nombre de bonbons qu'il reste à collecter pour [objective], jamais en dessous de 0 (EF-25). */
    fun remaining(objective: Level.TileObjective): Int = max(0, objective.goal - collectedCount(objective.tile))

    /**
     * Demande l'échange des cases [from] et [to]. Si l'échange est valide, joue le coup complet :
     * décompte du coup, vagues successives jusqu'à une grille stable, puis vérification de la fin du niveau.
     */
    fun play(from: Position, to: Position): TurnResult {
        if (status != GameStatus.Playing || !areNeighbours(from, to)) return TurnResult(TurnOutcome.Ignored)
        if (!mechanics.isSwapAllowed(from, to)) return TurnResult(TurnOutcome.Rejected)

        mechanics.swapTiles(from, to)
        movesLeft--
        val waves = resolveWaves(from, to)
        status = computeStatus()
        return TurnResult(TurnOutcome.Played, waves)
    }

    /**
     * Rejouer / Recommencer (EF-31) : recharge la grille et la réserve de départ,
     * et remet à zéro le score, les coups et les objectifs.
     */
    fun restart() {
        level.restoreStart()
        resetCounters()
    }

    /**
     * Nouvelle grille / Mélanger (EF-32) : remplace chaque case par un bonbon tiré au hasard, en retirant
     * tant qu'il forme un alignement avec ses voisins déjà placés, puis remet à zéro le score, les coups et les objectifs.
     * La réserve est laissée dans son état actuel.
     */
    fun shuffle() {
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                field[column, row] = drawTileWithoutAlignment(column, row)
            }
        }
        resetCounters()
    }

    private fun drawTileWithoutAlignment(column: Int, row: Int): Tile {
        var tile: Tile
        do {
            tile = level.randomTile()
        } while (completesAlignment(tile, column, row))
        return tile
    }

    /** Vrai si [tile] placé en ([column], [row]) aligne 3 bonbons avec les deux voisins de gauche ou du dessus. */
    private fun completesAlignment(tile: Tile, column: Int, row: Int): Boolean {
        val before = GameMechanics.MIN_ALIGNMENT_LENGTH - 1
        val left = (1..before).all { field[column - it, row] == tile }
        val above = (1..before).all { field[column, row - it] == tile }
        return left || above
    }

    private fun resetCounters() {
        score = 0
        movesLeft = level.maxMoves
        collected.clear()
        status = GameStatus.Playing
    }

    private fun areNeighbours(a: Position, b: Position): Boolean =
        field[a] != Tile.OutOfSpace && field[b] != Tile.OutOfSpace &&
            abs(a.column - b.column) + abs(a.row - b.row) == 1

    /** Première vague sur les alignements des cases échangées (EF-07), puis réactions en chaîne (EF-14). */
    private fun resolveWaves(from: Position, to: Position): List<Wave> {
        val firstAlignments = (alignmentsThrough(from) + alignmentsThrough(to)).distinct()
        var toRemove = firstAlignments.flatten().toSet()
        var multiplier = if (firstAlignments.size > 1) MULTI_ALIGNMENT_MULTIPLIER else FIRST_WAVE_MULTIPLIER

        val waves = mutableListOf<Wave>()
        while (toRemove.isNotEmpty()) {
            waves += playWave(toRemove, multiplier)
            toRemove = allAlignedPositions()
            multiplier++
        }
        return waves
    }

    /** Les alignements (au moins 3 bonbons) verticaux et horizontaux passant par [pos], chacun en ensemble de positions. */
    private fun alignmentsThrough(pos: Position): List<Set<Position>> =
        listOf(mechanics.getVerticalSurroundings(pos), mechanics.getHorizontalSurroundings(pos))
            .filter { it.size >= GameMechanics.MIN_ALIGNMENT_LENGTH && it.first().tile.isTile() }
            .map { cells -> cells.map { it.position }.toSet() }

    private fun allAlignedPositions(): Set<Position> =
        (0 until field.rowSize).flatMap { row -> (0 until field.columnsSize).map { Position(it, row) } }
            .filter { mechanics.isInRowWithThree(it) }
            .toSet()

    /** Supprime les bonbons (chacun compté une fois, EF-09), compte les points (EF-17), fait tomber et remplit. */
    private fun playWave(positions: Set<Position>, multiplier: Int): Wave {
        val removed = positions.sortedWith(compareBy<Position> { it.row }.thenBy { it.column })
            .map { field.getTileCell(it) }
        val points = wavePoints(removed.size, multiplier)
        score += points
        collect(removed)
        removed.forEach { mechanics.removeTile(it.position) }

        val drops = mechanics.dropAllToGround()
        val inserts = mechanics.getNewTileMoves { level.getNextTile(it) }
        mechanics.insert(inserts)
        return Wave(removed, multiplier, points, drops, inserts)
    }

    private fun collect(cells: List<TileCell>) {
        cells.forEach { collected[it.tile] = collectedCount(it.tile) + 1 }
    }

    /** La victoire l'emporte sur la défaite si elle arrive au dernier coup (EF-28, EF-29). */
    private fun computeStatus(): GameStatus = when {
        level.objectives.all { remaining(it) == 0 } -> GameStatus.Won
        movesLeft <= 0 -> GameStatus.Lost
        else -> GameStatus.Playing
    }

    companion object {
        /** Points rapportés par bonbon supprimé, avant multiplicateur. */
        const val POINTS_PER_TILE = 20

        /** Multiplicateur de la première vague quand l'échange forme un seul alignement. */
        const val FIRST_WAVE_MULTIPLIER = 1

        /** Multiplicateur de la première vague quand l'échange forme plusieurs alignements d'un coup. */
        const val MULTI_ALIGNMENT_MULTIPLIER = 2

        /** Points d'une vague : bonbons supprimés × [POINTS_PER_TILE] × multiplicateur (EF-17). */
        fun wavePoints(removedCount: Int, multiplier: Int): Int = removedCount * POINTS_PER_TILE * multiplier
    }
}
