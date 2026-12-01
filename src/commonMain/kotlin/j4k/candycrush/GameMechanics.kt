package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/**
 * Encapsule les règles de manipulation de la grille [field] : échange, détection d'alignements, chute et remplissage.
 */
class GameMechanics(val field: GameField) {

    /** Déplacement d'un bonbon existant de [tile] vers le trou [target]. */
    data class Move(
        val target: Position,
        val tile: Position
    )

    /** Insertion d'un nouveau bonbon [tile] dans le trou [target], triée du bas vers le haut. */
    data class InsertMove(
        val target: Position,
        val tile: Tile
    ) : Comparable<InsertMove> {
        override fun compareTo(other: InsertMove): Int {
            val rowCmp = other.target.row.compareTo(this.target.row)
            return if (rowCmp != 0) rowCmp else this.target.column.compareTo(other.target.column)
        }
    }

    /** Échange le contenu des cases [a] et [b] si les deux sont dans les bornes de la grille. */
    fun swapTiles(a: Position, b: Position) {
        val tileA = field[a]
        val tileB = field[b]
        if (tileA == Tile.OutOfSpace || tileB == Tile.OutOfSpace) return
        field[a] = tileB
        field[b] = tileA
    }

    /**
     * Vérifie si l'échange entre [a] et [b] est valide (cases voisines contenant des bonbons formant un alignement).
     * Laisse la grille inchangée après l'appel.
     */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        val tileA = field[a]
        val tileB = field[b]
        if (!tileA.isTile() || !tileB.isTile()) return false

        val dCol = kotlin.math.abs(a.column - b.column)
        val dRow = kotlin.math.abs(a.row - b.row)
        if (dCol + dRow != 1) return false

        swapTiles(a, b)
        val allowed = isInRowWithThree(a) || isInRowWithThree(b)
        swapTiles(a, b)
        return allowed
    }

    /** Remplace la case à [position] par [Tile.Hole]. */
    fun removeTile(position: Position) {
        if (field[position] != Tile.OutOfSpace) {
            field[position] = Tile.Hole
        }
    }

    /**
     * Renvoie la suite continue horizontale de bonbons identiques passant par [pos], triée de gauche à droite.
     */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> {
        val origin = field[pos]
        if (!origin.isTile()) return listOf(field.getTileCell(pos))

        var left = pos.column
        while (field[left - 1, pos.row] == origin) {
            left--
        }
        var right = pos.column
        while (field[right + 1, pos.row] == origin) {
            right++
        }
        return (left..right).map { c -> field.getTileCell(c, pos.row) }
    }

    /**
     * Renvoie la suite continue verticale de bonbons identiques passant par [pos], triée de haut en bas.
     */
    fun getVerticalSurroundings(pos: Position): List<TileCell> {
        val origin = field[pos]
        if (!origin.isTile()) return listOf(field.getTileCell(pos))

        var top = pos.row
        while (field[pos.column, top - 1] == origin) {
            top--
        }
        var bottom = pos.row
        while (field[pos.column, bottom + 1] == origin) {
            bottom++
        }
        return (top..bottom).map { r -> field.getTileCell(pos.column, r) }
    }

    /** Indique si [pos] appartient à un alignement horizontal ou vertical d'au moins 3 bonbons identiques. */
    fun isInRowWithThree(pos: Position): Boolean {
        if (!field[pos].isTile()) return false
        return getHorizontalSurroundings(pos).size >= MIN_MATCH_LENGTH ||
            getVerticalSurroundings(pos).size >= MIN_MATCH_LENGTH
    }

    /**
     * Renvoie l'alignement vertical passant par [pos] (si ≥ 3) suivi de l'alignement horizontal passant par [pos] (si ≥ 3).
     */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        if (!field[pos].isTile()) return emptyList()
        val vertical = getVerticalSurroundings(pos).takeIf { it.size >= MIN_MATCH_LENGTH }.orEmpty()
        val horizontal = getHorizontalSurroundings(pos).takeIf { it.size >= MIN_MATCH_LENGTH }.orEmpty()
        return vertical + horizontal
    }

    /**
     * Trouve le prochain mouvement de chute dans [column] en partant du bas :
     * premier trou rencontré, puis premier bonbon situé au-dessus.
     */
    fun getNextDropMove(column: Int): Move? {
        if (column !in 0 until field.columnsSize) return null
        var lowestHoleRow = -1
        for (row in (field.rowSize - 1) downTo 0) {
            if (field[column, row].isHole()) {
                lowestHoleRow = row
                break
            }
        }
        if (lowestHoleRow <= 0) return null

        for (row in (lowestHoleRow - 1) downTo 0) {
            val tile = field[column, row]
            if (tile.isTile()) {
                return Move(
                    target = Position(column, lowestHoleRow),
                    tile = Position(column, row)
                )
            }
        }
        return null
    }

    /** Applique un déplacement [move] sur la grille. */
    fun move(move: Move) {
        val movingTile = field[move.tile]
        field[move.target] = movingTile
        field[move.tile] = Tile.Hole
    }

    /** Fait tomber tous les bonbons de [column] jusqu'en bas et renvoie la liste des mouvements effectués. */
    fun dropToGround(column: Int): List<Move> {
        val moves = mutableListOf<Move>()
        while (true) {
            val next = getNextDropMove(column) ?: break
            move(next)
            moves.add(next)
        }
        return moves
    }

    /** Applique [dropToGround] sur toutes les colonnes de gauche à droite. */
    fun dropAllToGround(): List<Move> {
        val allMoves = mutableListOf<Move>()
        for (column in 0 until field.columnsSize) {
            allMoves.addAll(dropToGround(column))
        }
        return allMoves
    }

    /** Renvoie la liste des positions contenant [Tile.Hole] dans la grille. */
    fun listEmptyCells(): List<Position> {
        val empty = mutableListOf<Position>()
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                if (field[column, row].isHole()) {
                    empty.add(Position(column, row))
                }
            }
        }
        return empty
    }

    /**
     * Calcule les insertions pour combler tous les trous, triées de la ligne la plus basse à la plus haute,
     * en interrogeant [tileStore] dans cet ordre sans modifier la grille.
     */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> {
        val sortedTargets = listEmptyCells()
            .sortedWith(compareByDescending<Position> { it.row }.thenBy { it.column })
        return sortedTargets.map { pos ->
            InsertMove(target = pos, tile = tileStore(pos.column))
        }
    }

    /** Place chaque bonbon des [moves] à sa position cible. */
    fun insert(moves: List<InsertMove>) {
        for (insertMove in moves) {
            field[insertMove.target] = insertMove.tile
        }
    }

    override fun toString(): String = field.toString()

    companion object {
        const val MIN_MATCH_LENGTH = 3
    }
}
