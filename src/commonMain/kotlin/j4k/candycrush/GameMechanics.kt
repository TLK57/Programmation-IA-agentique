package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlin.math.abs

/**
 * Regroupe les opérations mécaniques de base sur une grille [field] (échanges, détection d'alignements,
 * suppression, chute et insertion de nouveaux bonbons).
 */
class GameMechanics(val field: GameField) {

    /**
     * Représente le déplacement d'un bonbon depuis [tile] vers le trou [target].
     */
    data class Move(
        val target: Position,
        val tile: Position
    )

    /**
     * Représente l'insertion d'un nouveau bonbon [tile] à la position [target].
     * L'ordre naturel trie les insertions de la ligne la plus basse vers la plus haute.
     */
    data class InsertMove(
        val target: Position,
        val tile: Tile
    ) : Comparable<InsertMove> {
        override fun compareTo(other: InsertMove): Int {
            val rowComparison = other.target.row.compareTo(target.row)
            return if (rowComparison != 0) rowComparison else target.column.compareTo(other.target.column)
        }
    }

    /** Échange directement le contenu des cases [a] et [b] si elles appartiennent à la grille. */
    fun swapTiles(a: Position, b: Position) {
        val tileA = field[a]
        val tileB = field[b]
        if (tileA == Tile.OutOfSpace || tileB == Tile.OutOfSpace) return
        field[a] = tileB
        field[b] = tileA
    }

    /**
     * Indique si l'échange entre [a] et [b] est valide (cases voisines contenant des bonbons
     * formant au moins un alignement après échange). Laisse [field] inchangé.
     */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (!areNeighbors(a, b)) return false
        if (field[a].isNotTile() || field[b].isNotTile()) return false

        swapTiles(a, b)
        val formsAlignment = isInRowWithThree(a) || isInRowWithThree(b)
        swapTiles(a, b)
        return formsAlignment
    }

    /** Remplace la case à [position] par un trou ([Tile.Hole]) si elle est dans la grille. */
    fun removeTile(position: Position) {
        if (field[position] != Tile.OutOfSpace) {
            field[position] = Tile.Hole
        }
    }

    /**
     * Retourne la suite horizontale continue de bonbons identiques passant par [pos],
     * triée de gauche à droite. Retourne uniquement [pos] si la case n'est pas un bonbon.
     */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> {
        val targetTile = field[pos]
        if (targetTile.isNotTile()) {
            return listOf(TileCell(targetTile, pos))
        }

        var left = pos.column
        while (field[left - 1, pos.row] == targetTile) {
            left--
        }

        var right = pos.column
        while (field[right + 1, pos.row] == targetTile) {
            right++
        }

        return (left..right).map { column -> field.getTileCell(column, pos.row) }
    }

    /**
     * Retourne la suite verticale continue de bonbons identiques passant par [pos],
     * triée de haut en bas. Retourne uniquement [pos] si la case n'est pas un bonbon.
     */
    fun getVerticalSurroundings(pos: Position): List<TileCell> {
        val targetTile = field[pos]
        if (targetTile.isNotTile()) {
            return listOf(TileCell(targetTile, pos))
        }

        var top = pos.row
        while (field[pos.column, top - 1] == targetTile) {
            top--
        }

        var bottom = pos.row
        while (field[pos.column, bottom + 1] == targetTile) {
            bottom++
        }

        return (top..bottom).map { row -> field.getTileCell(pos.column, row) }
    }

    /** Indique si la case [pos] fait partie d'un alignement horizontal ou vertical d'au moins 3 bonbons. */
    fun isInRowWithThree(pos: Position): Boolean {
        if (field[pos].isNotTile()) return false
        return getVerticalSurroundings(pos).size >= MIN_MATCH_LENGTH ||
            getHorizontalSurroundings(pos).size >= MIN_MATCH_LENGTH
    }

    /**
     * Retourne l'alignement vertical passant par [pos] (si >= 3) suivi de l'alignement horizontal
     * passant par [pos] (si >= 3). Retourne une liste vide si aucun alignement ou si la case n'est pas un bonbon.
     */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        if (field[pos].isNotTile()) return emptyList()

        val connected = mutableListOf<TileCell>()
        val vertical = getVerticalSurroundings(pos)
        if (vertical.size >= MIN_MATCH_LENGTH) {
            connected.addAll(vertical)
        }
        val horizontal = getHorizontalSurroundings(pos)
        if (horizontal.size >= MIN_MATCH_LENGTH) {
            connected.addAll(horizontal)
        }
        return connected
    }

    /**
     * Recherche de bas en haut le premier trou de [column] ayant un bonbon au-dessus de lui
     * et retourne le déplacement correspondant, ou `null` si la colonne est tassée.
     */
    fun getNextDropMove(column: Int): Move? {
        if (column !in 0 until field.columnsSize) return null

        val lowestHoleRow = (field.rowSize - 1 downTo 0)
            .firstOrNull { row -> field[column, row].isHole() }
            ?: return null

        val fallingTileRow = (lowestHoleRow - 1 downTo 0)
            .firstOrNull { row -> field[column, row].isTile() }
            ?: return null

        return Move(
            target = Position(column, lowestHoleRow),
            tile = Position(column, fallingTileRow)
        )
    }

    /** Exécute le déplacement [move] en plaçant le bonbon de départ dans la cible et un trou au départ. */
    fun move(move: Move) {
        val movingTile = field[move.tile]
        if (movingTile == Tile.OutOfSpace || field[move.target] == Tile.OutOfSpace) return
        field[move.target] = movingTile
        field[move.tile] = Tile.Hole
    }

    /** Fait tomber tous les bonbons de [column] vers le bas et retourne la liste des déplacements effectués. */
    fun dropToGround(column: Int): List<Move> {
        val moves = mutableListOf<Move>()
        while (true) {
            val nextMove = getNextDropMove(column) ?: break
            move(nextMove)
            moves.add(nextMove)
        }
        return moves
    }

    /** Fait tomber tous les bonbons de toutes les colonnes de gauche à droite. */
    fun dropAllToGround(): List<Move> =
        (0 until field.columnsSize).flatMap { column -> dropToGround(column) }

    /** Retourne les positions de tous les trous ([Tile.Hole]) présents dans la grille. */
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
     * Calcule les insertions à effectuer pour combler tous les trous sans modifier la grille,
     * triées de la ligne la plus basse à la plus haute en interrogeant [tileStore] dans cet ordre.
     */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> {
        val sortedEmptyPositions = listEmptyCells().sortedWith(
            compareByDescending<Position> { it.row }.thenBy { it.column }
        )
        return sortedEmptyPositions.map { pos ->
            InsertMove(target = pos, tile = tileStore(pos.column))
        }
    }

    /** Applique la liste d'insertions [moves] sur la grille. */
    fun insert(moves: List<InsertMove>) {
        for (insertMove in moves) {
            if (field[insertMove.target] != Tile.OutOfSpace) {
                field[insertMove.target] = insertMove.tile
            }
        }
    }

    override fun toString(): String = field.toString()

    private fun areNeighbors(a: Position, b: Position): Boolean =
        abs(a.column - b.column) + abs(a.row - b.row) == 1

    companion object {
        const val MIN_MATCH_LENGTH = 3
    }
}
