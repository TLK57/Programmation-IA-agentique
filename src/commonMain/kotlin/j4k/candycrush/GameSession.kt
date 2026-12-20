package j4k.candycrush

import j4k.candycrush.GameMechanics.InsertMove
import j4k.candycrush.GameMechanics.Move
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/**
 * État d'avancement de la partie.
 */
enum class GameStatus {
    PLAYING,
    WON,
    LOST
}

/**
 * Gère une session complète de niveau : coups restants, score, multiplicateur de vagues,
 * suivi des objectifs et détection de victoire ou de défaite sans dépendance graphique.
 */
class GameSession(val level: Level) {

    /** Mécaniques opérant directement sur la grille du niveau. */
    val mechanics: GameMechanics = GameMechanics(level.field)

    /** Score total accumulé depuis le début de la partie. */
    var score: Int = 0
        private set

    /** Nombre de coups restants, toujours supérieur ou égal à 0. */
    var movesLeft: Int = level.maxMoves.coerceAtLeast(0)
        private set

    /** État courant de la partie ([GameStatus.PLAYING], [GameStatus.WON] ou [GameStatus.LOST]). */
    var status: GameStatus = GameStatus.PLAYING
        private set

    private val collectedByTile: MutableMap<Tile, Int> = mutableMapOf()

    /**
     * Décrit une vague prête à être résolue (cases uniques à supprimer et multiplicateur associé).
     */
    data class PendingWave(
        val cells: List<TileCell>,
        val multiplier: Int
    )

    /**
     * Résultat chiffré de la suppression d'une vague.
     */
    data class WaveScore(
        val removedCells: List<TileCell>,
        val multiplier: Int,
        val points: Int
    )

    /**
     * Détail complet d'une vague résolue (suppression, score, chutes et insertions).
     */
    data class WaveResult(
        val removedCells: List<TileCell>,
        val multiplier: Int,
        val points: Int,
        val dropMoves: List<Move>,
        val insertMoves: List<InsertMove>
    )

    /**
     * Résultat complet d'un coup joué avec [playMove].
     */
    data class MoveResult(
        val valid: Boolean,
        val waves: List<WaveResult>,
        val score: Int,
        val movesLeft: Int,
        val status: GameStatus
    )

    /**
     * Renvoie le nombre de bonbons de type [tile] collectés depuis le début de la partie.
     */
    fun collectedCount(tile: Tile): Int = collectedByTile[tile] ?: 0

    /**
     * Renvoie le nombre de bonbons de type [tile] qu'il reste à collecter pour cet objectif,
     * jamais inférieur à 0.
     */
    fun remainingObjective(tile: Tile): Int {
        val objective = level.objectives.firstOrNull { it.tile == tile } ?: return 0
        return (objective.goal - collectedCount(tile)).coerceAtLeast(0)
    }

    /**
     * Renvoie la liste des objectifs avec la quantité restante pour chacun.
     */
    fun remainingObjectives(): List<Level.TileObjective> =
        level.objectives.map { Level.TileObjective(it.tile, remainingObjective(it.tile)) }

    /**
     * Indique si tous les objectifs du niveau sont atteints.
     */
    fun isWon(): Boolean =
        level.objectives.all { collectedCount(it.tile) >= it.goal }

    /**
     * Indique si la partie est perdue (plus aucun coup restant sans avoir atteint tous les objectifs).
     */
    fun isLost(): Boolean =
        movesLeft <= 0 && !isWon()

    /**
     * Indique si l'échange entre [a] et [b] peut être tenté dans l'état actuel de la partie.
     */
    fun canStartMove(a: Position, b: Position): Boolean =
        status == GameStatus.PLAYING && movesLeft > 0 && mechanics.isSwapAllowed(a, b)

    /**
     * Démarre un coup valide en échangeant [a] et [b], en décrémentant le compteur de coups
     * et en renvoyant la première vague à résoudre, ou `null` si le coup est invalide.
     */
    fun startMove(a: Position, b: Position): PendingWave? {
        if (!canStartMove(a, b)) return null

        mechanics.swapTiles(a, b)
        movesLeft = (movesLeft - 1).coerceAtLeast(0)

        val cells = collectUniqueMatches(listOf(a, b))
        val multiplier = computeInitialMultiplier(a, b)
        return PendingWave(cells = cells, multiplier = multiplier)
    }

    /**
     * Supprime les cases [cells] de la grille, crédite les points (`nb * 20 * multiplier`)
     * et met à jour les compteurs d'objectifs (chaque bonbon compté une seule fois).
     */
    fun applyRemoval(cells: List<TileCell>, multiplier: Int): WaveScore {
        val uniqueCells = cells.distinctBy { it.position }
        uniqueCells.forEach { cell ->
            if (cell.tile.isTile()) {
                collectedByTile[cell.tile] = collectedCount(cell.tile) + 1
            }
            mechanics.removeTile(cell.position)
        }
        val points = uniqueCells.size * POINTS_PER_TILE * multiplier
        score += points
        return WaveScore(removedCells = uniqueCells, multiplier = multiplier, points = points)
    }

    /**
     * Fait tomber les bonbons au-dessus des trous puis remplit la grille depuis la réserve
     * (ou au hasard si elle est vide), et renvoie les déplacements de chute et d'insertion.
     */
    fun applyDropAndFill(): Pair<List<Move>, List<InsertMove>> {
        val dropMoves = mechanics.dropAllToGround()
        val insertMoves = mechanics.getNewTileMoves { column -> level.getNextTile(column) }
        mechanics.insert(insertMoves)
        return dropMoves to insertMoves
    }

    /**
     * Recherche de nouveaux alignements sur toute la grille pour une vague de réaction en chaîne
     * en incrémentant le multiplicateur de `+1`, ou renvoie `null` si la grille est stable.
     */
    fun findChainWaveMatches(previousMultiplier: Int): PendingWave? {
        val allPositions = buildList {
            for (row in 0 until level.field.rowSize) {
                for (column in 0 until level.field.columnsSize) {
                    add(Position(column, row))
                }
            }
        }
        val matched = collectUniqueMatches(allPositions)
        if (matched.isEmpty()) return null
        return PendingWave(
            cells = matched,
            multiplier = previousMultiplier + MULTIPLIER_INCREMENT
        )
    }

    /**
     * Évalue et met à jour l'état de fin de partie une fois la grille stabilisée (EF-27 à EF-29).
     */
    fun finishMove(): GameStatus {
        status = when {
            isWon() -> GameStatus.WON
            isLost() -> GameStatus.LOST
            else -> GameStatus.PLAYING
        }
        return status
    }

    /**
     * Joue un coup complet de manière synchrone et déterministe : échange, toutes les vagues
     * (suppression, chute, remplissage, réactions en chaîne) et évaluation finale du niveau.
     */
    fun playMove(a: Position, b: Position): MoveResult {
        var currentWave = startMove(a, b)
            ?: return MoveResult(
                valid = false,
                waves = emptyList(),
                score = score,
                movesLeft = movesLeft,
                status = status
            )

        val resolvedWaves = mutableListOf<WaveResult>()
        while (true) {
            val waveScore = applyRemoval(currentWave.cells, currentWave.multiplier)
            val (dropMoves, insertMoves) = applyDropAndFill()
            resolvedWaves.add(
                WaveResult(
                    removedCells = waveScore.removedCells,
                    multiplier = waveScore.multiplier,
                    points = waveScore.points,
                    dropMoves = dropMoves,
                    insertMoves = insertMoves
                )
            )
            currentWave = findChainWaveMatches(currentWave.multiplier) ?: break
        }

        val finalStatus = finishMove()
        return MoveResult(
            valid = true,
            waves = resolvedWaves,
            score = score,
            movesLeft = movesLeft,
            status = finalStatus
        )
    }

    /**
     * Recharge la grille et la réserve d'origine, puis réinitialise le score,
     * les coups restants et les objectifs (EF-31).
     */
    fun restart() {
        level.reset()
        resetProgress()
    }

    /**
     * Remplit toute la grille avec des bonbons tirés via [randomTileProvider] sans créer
     * d'alignement initial, restaure la réserve et réinitialise score, coups et objectifs (EF-32).
     */
    fun shuffle(randomTileProvider: () -> Tile = { Tile.randomTile() }) {
        level.reset()
        val field = level.field
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                field[column, row] = Tile.Hole
            }
        }
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val pos = Position(column, row)
                do {
                    field[pos] = randomTileProvider()
                } while (mechanics.isInRowWithThree(pos))
            }
        }
        resetProgress()
    }

    private fun resetProgress() {
        score = 0
        movesLeft = level.maxMoves.coerceAtLeast(0)
        collectedByTile.clear()
        status = GameStatus.PLAYING
    }

    private fun collectUniqueMatches(positions: List<Position>): List<TileCell> {
        val unique = linkedMapOf<Position, TileCell>()
        for (pos in positions) {
            for (cell in mechanics.getConnectedTiles(pos)) {
                if (cell.position !in unique) {
                    unique[cell.position] = cell
                }
            }
        }
        return unique.values.toList()
    }

    private fun computeInitialMultiplier(a: Position, b: Position): Int {
        val distinctAlignments = mutableSetOf<Set<Position>>()
        for (pos in listOf(a, b)) {
            val horizontal = mechanics.getHorizontalSurroundings(pos)
            if (horizontal.size >= MIN_MATCH_LENGTH) {
                distinctAlignments.add(horizontal.map { it.position }.toSet())
            }
            val vertical = mechanics.getVerticalSurroundings(pos)
            if (vertical.size >= MIN_MATCH_LENGTH) {
                distinctAlignments.add(vertical.map { it.position }.toSet())
            }
        }
        return if (distinctAlignments.size > 1) MULTI_ALIGNMENT_MULTIPLIER else INITIAL_MULTIPLIER
    }

    companion object {
        /** Points de base par bonbon supprimé (EF-17). */
        const val POINTS_PER_TILE = 20

        /** Multiplicateur de départ pour un alignement simple (EF-18). */
        const val INITIAL_MULTIPLIER = 1

        /** Multiplicateur de départ lorsque l'échange forme plusieurs alignements d'un coup (EF-18). */
        const val MULTI_ALIGNMENT_MULTIPLIER = 2

        /** Incrément du multiplicateur à chaque vague de réaction en chaîne (EF-18). */
        const val MULTIPLIER_INCREMENT = 1

        private const val MIN_MATCH_LENGTH = 3
    }
}
