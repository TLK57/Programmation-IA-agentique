package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlin.math.abs

/**
 * Fournit les opérations de mécanique de jeu directement sur la grille [field].
 */
class GameMechanics(val field: GameField) {

    /**
     * Échange le contenu des cases [a] et [b] si les deux positions sont dans la grille.
     */
    fun swapTiles(a: Position, b: Position) {
        val tileA = field[a]
        val tileB = field[b]
        if (tileA == Tile.OutOfSpace || tileB == Tile.OutOfSpace) return
        field[a] = tileB
        field[b] = tileA
    }

    /**
     * Indique si l'échange entre les cases voisines [a] et [b] est valide (EF-03),
     * en laissant la grille inchangée après vérification.
     */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (!areNeighbors(a, b)) return false
        if (field[a].isNotTile() || field[b].isNotTile()) return false

        swapTiles(a, b)
        val allowed = isInRowWithThree(a) || isInRowWithThree(b)
        swapTiles(a, b)
        return allowed
    }

    /**
     * Supprime le contenu de la case [position] en le remplaçant par un trou ([Tile.Hole]).
     */
    fun removeTile(position: Position) {
        field[position] = Tile.Hole
    }

    /**
     * Renvoie la suite continue de bonbons identiques passant horizontalement par [pos],
     * triée de gauche à droite. Pour une case qui n'est pas un bonbon, renvoie uniquement cette case.
     */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> =
        getSurroundings(pos, deltaCol = 1, deltaRow = 0)

    /**
     * Renvoie la suite continue de bonbons identiques passant verticalement par [pos],
     * triée de haut en bas. Pour une case qui n'est pas un bonbon, renvoie uniquement cette case.
     */
    fun getVerticalSurroundings(pos: Position): List<TileCell> =
        getSurroundings(pos, deltaCol = 0, deltaRow = 1)

    /**
     * Indique si la case [pos] fait partie d'un alignement horizontal ou vertical
     * d'au moins trois bonbons identiques.
     */
    fun isInRowWithThree(pos: Position): Boolean =
        getHorizontalSurroundings(pos).size >= MIN_MATCH_LENGTH ||
            getVerticalSurroundings(pos).size >= MIN_MATCH_LENGTH

    /**
     * Renvoie l'alignement vertical puis l'alignement horizontal passant par [pos]
     * lorsqu'ils comportent au moins trois bonbons identiques, ou une liste vide sinon.
     */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        val vertical = getVerticalSurroundings(pos)
        val horizontal = getHorizontalSurroundings(pos)
        val connected = mutableListOf<TileCell>()
        if (vertical.size >= MIN_MATCH_LENGTH) {
            connected.addAll(vertical)
        }
        if (horizontal.size >= MIN_MATCH_LENGTH) {
            connected.addAll(horizontal)
        }
        return connected
    }

    /**
     * Renvoie le prochain déplacement de chute dans la colonne [column] en la parcourant
     * du bas vers le haut (premier trou trouvé, puis premier bonbon au-dessus), ou `null`
     * si aucun bonbon n'a de trou en dessous.
     */
    fun getNextDropMove(column: Int): Move? {
        if (column !in 0 until field.columnsSize) return null
        val targetRow = (field.rowSize - 1 downTo 0).firstOrNull { row ->
            field[column, row].isHole()
        } ?: return null
        val sourceRow = (targetRow - 1 downTo 0).firstOrNull { row ->
            field[column, row].isTile()
        } ?: return null
        return Move(target = Position(column, targetRow), tile = Position(column, sourceRow))
    }

    /**
     * Déplace le bonbon de `move.tile` vers `move.target` et laisse un trou en `move.tile`.
     */
    fun move(move: Move) {
        if (move.target == move.tile) return
        val tile = field[move.tile]
        if (tile == Tile.OutOfSpace || field[move.target] == Tile.OutOfSpace) return
        field[move.target] = tile
        field[move.tile] = Tile.Hole
    }

    /**
     * Fait tomber tous les bonbons de la colonne [column] jusqu'au bas ou sur un autre bonbon
     * en conservant leur ordre vertical, et renvoie les déplacements effectués dans l'ordre.
     */
    fun dropToGround(column: Int): List<Move> {
        val moves = mutableListOf<Move>()
        while (true) {
            val nextMove = getNextDropMove(column) ?: break
            move(nextMove)
            moves.add(nextMove)
        }
        return moves
    }

    /**
     * Applique [dropToGround] sur toutes les colonnes de gauche à droite et renvoie
     * l'ensemble des déplacements effectués dans l'ordre.
     */
    fun dropAllToGround(): List<Move> =
        (0 until field.columnsSize).flatMap { column -> dropToGround(column) }

    /**
     * Renvoie les positions de tous les trous ([Tile.Hole]) présents dans la grille.
     */
    fun listEmptyCells(): List<Position> {
        val emptyCells = mutableListOf<Position>()
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val pos = Position(column, row)
                if (field[pos].isHole()) {
                    emptyCells.add(pos)
                }
            }
        }
        return emptyCells
    }

    /**
     * Calcule les insertions pour combler chaque trou de la grille, triées de la ligne la plus basse
     * à la plus haute, en interrogeant [tileStore] dans cet ordre sans modifier la grille.
     */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> =
        listEmptyCells()
            .sortedWith(compareByDescending<Position> { it.row }.thenBy { it.column })
            .map { pos -> InsertMove(target = pos, tile = tileStore(pos.column)) }

    /**
     * Insère chaque bonbon de [moves] à sa position cible dans la grille.
     */
    fun insert(moves: List<InsertMove>) {
        moves.forEach { field[it.target] = it.tile }
    }

    /**
     * Renvoie la notation textuelle de la grille [field].
     */
    override fun toString(): String = field.toString()

    /**
     * Représente le déplacement d'un bonbon depuis [tile] vers la case cible [target].
     */
    data class Move(val target: Position, val tile: Position)

    /**
     * Représente l'insertion d'un nouveau bonbon [tile] à la position [target],
     * ordonnée naturellement de la ligne la plus basse à la ligne la plus haute.
     */
    data class InsertMove(val target: Position, val tile: Tile) : Comparable<InsertMove> {
        override fun compareTo(other: InsertMove): Int {
            val rowOrder = other.target.row.compareTo(this.target.row)
            return if (rowOrder != 0) rowOrder else this.target.column.compareTo(other.target.column)
        }
    }

    private fun areNeighbors(a: Position, b: Position): Boolean =
        abs(a.column - b.column) + abs(a.row - b.row) == 1

    private fun getSurroundings(pos: Position, deltaCol: Int, deltaRow: Int): List<TileCell> {
        val centerTile = field[pos]
        if (centerTile.isNotTile()) {
            return listOf(field.getTileCell(pos))
        }

        var startOffset = 0
        while (field[pos.column + (startOffset - 1) * deltaCol, pos.row + (startOffset - 1) * deltaRow] == centerTile) {
            startOffset--
        }
        var endOffset = 0
        while (field[pos.column + (endOffset + 1) * deltaCol, pos.row + (endOffset + 1) * deltaRow] == centerTile) {
            endOffset++
        }

        return (startOffset..endOffset).map { offset ->
            field.getTileCell(pos.column + offset * deltaCol, pos.row + offset * deltaRow)
        }
    }

    private companion object {
        const val MIN_MATCH_LENGTH = 3
    }
}
