package j4k.candycrush

import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/** Règles de manipulation et de résolution d'une grille. */
class GameMechanics(val field: GameField) {
    /** Déplacement d'un bonbon existant vers un trou. */
    data class Move(val target: Position, val tile: Position)

    /** Insertion d'un nouveau bonbon, ordonnée du bas vers le haut. */
    data class InsertMove(val target: Position, val tile: Tile) : Comparable<InsertMove> {
        /** Compare deux insertions du bas vers le haut, puis de gauche à droite. */
        override fun compareTo(other: InsertMove): Int =
            compareValuesBy(this, other, { -it.target.row }, { it.target.column })
    }

    /** Échange le contenu des deux positions indiquées. */
    fun swapTiles(a: Position, b: Position) {
        val first = field[a]
        field[a] = field[b]
        field[b] = first
    }

    /** Vérifie qu'un échange voisin forme un alignement, sans laisser la grille modifiée. */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (!areNeighbors(a, b) || !field[a].isTile() || !field[b].isTile()) return false
        swapTiles(a, b)
        val allowed = try {
            isInRowWithThree(a) || isInRowWithThree(b)
        } finally {
            swapTiles(a, b)
        }
        return allowed
    }

    /** Remplace une case par un trou. */
    fun removeTile(position: Position) {
        field[position] = Tile.Hole
    }

    /** Renvoie la suite horizontale continue du même bonbon, de gauche à droite. */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> {
        val tile = field[pos]
        if (!tile.isTile()) return listOf(field.getTileCell(pos))
        var left = pos.column
        var right = pos.column
        while (field[left - 1, pos.row] == tile) left--
        while (field[right + 1, pos.row] == tile) right++
        return (left..right).map { field.getTileCell(it, pos.row) }
    }

    /** Renvoie la suite verticale continue du même bonbon, de haut en bas. */
    fun getVerticalSurroundings(pos: Position): List<TileCell> {
        val tile = field[pos]
        if (!tile.isTile()) return listOf(field.getTileCell(pos))
        var top = pos.row
        var bottom = pos.row
        while (field[pos.column, top - 1] == tile) top--
        while (field[pos.column, bottom + 1] == tile) bottom++
        return (top..bottom).map { field.getTileCell(pos.column, it) }
    }

    /** Indique si la position appartient à une suite horizontale ou verticale d'au moins trois. */
    fun isInRowWithThree(pos: Position): Boolean =
        getHorizontalSurroundings(pos).size >= MIN_MATCH_SIZE ||
            getVerticalSurroundings(pos).size >= MIN_MATCH_SIZE

    /** Renvoie l'alignement vertical, puis horizontal, qui passe par la position. */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        if (!field[pos].isTile()) return emptyList()
        val vertical = getVerticalSurroundings(pos).takeIf { it.size >= MIN_MATCH_SIZE }.orEmpty()
        val horizontal = getHorizontalSurroundings(pos).takeIf { it.size >= MIN_MATCH_SIZE }.orEmpty()
        return vertical + horizontal
    }

    /** Trouve le premier bonbon au-dessus du trou le plus bas de la colonne. */
    fun getNextDropMove(column: Int): Move? {
        if (column !in 0 until field.columnsSize) return null
        for (holeRow in field.rowSize - 1 downTo 0) {
            if (!field[column, holeRow].isHole()) continue
            for (tileRow in holeRow - 1 downTo 0) {
                if (field[column, tileRow].isTile()) {
                    return Move(Position(column, holeRow), Position(column, tileRow))
                }
            }
        }
        return null
    }

    /** Déplace le bonbon d'une case et laisse un trou à sa position de départ. */
    fun move(move: Move) {
        field[move.target] = field[move.tile]
        field[move.tile] = Tile.Hole
    }

    /** Fait tomber les bonbons d'une colonne en conservant leur ordre. */
    fun dropToGround(column: Int): List<Move> {
        val moves = mutableListOf<Move>()
        while (true) {
            val move = getNextDropMove(column) ?: break
            move(move)
            moves += move
        }
        return moves
    }

    /** Fait tomber les bonbons de toutes les colonnes, de gauche à droite. */
    fun dropAllToGround(): List<Move> =
        (0 until field.columnsSize).flatMap { dropToGround(it) }

    /** Renvoie les positions des cases vides dans l'ordre de lecture de la grille. */
    fun listEmptyCells(): List<Position> = buildList {
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                if (field[column, row].isHole()) add(Position(column, row))
            }
        }
    }

    /** Prépare les insertions du bas vers le haut sans modifier la grille. */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> =
        listEmptyCells()
            .sortedWith(compareByDescending<Position> { it.row }.thenBy { it.column })
            .map { position -> InsertMove(position, tileStore(position.column)) }

    /** Insère les bonbons aux positions indiquées. */
    fun insert(moves: List<InsertMove>) {
        moves.forEach { field[it.target] = it.tile }
    }

    /** Renvoie les lignes complètes formant des alignements sur toute la grille. */
    internal fun listMatchLines(): List<List<Position>> {
        val lines = mutableListOf<List<Position>>()
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val position = Position(column, row)
                if (!field[position].isTile()) continue
                val horizontal = getHorizontalSurroundings(position)
                if (horizontal.size >= MIN_MATCH_SIZE && column == horizontal.first().position.column) {
                    lines += horizontal.map { it.position }
                }
                val vertical = getVerticalSurroundings(position)
                if (vertical.size >= MIN_MATCH_SIZE && row == vertical.first().position.row) {
                    lines += vertical.map { it.position }
                }
            }
        }
        return lines
    }

    /** Renvoie le texte de la grille manipulée. */
    override fun toString(): String = field.toString()

    private fun areNeighbors(a: Position, b: Position): Boolean =
        (a.column == b.column && kotlin.math.abs(a.row - b.row) == 1) ||
            (a.row == b.row && kotlin.math.abs(a.column - b.column) == 1)

    companion object {
        /** Taille minimale d'un alignement supprimable. */
        const val MIN_MATCH_SIZE = 3
    }
}

/** Alias conservant le nom historique du déplacement dans le paquet. */
typealias Move = GameMechanics.Move

/** Alias conservant le nom historique de l'insertion dans le paquet. */
typealias InsertMove = GameMechanics.InsertMove
