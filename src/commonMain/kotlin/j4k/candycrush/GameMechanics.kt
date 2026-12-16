package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/** Fournit les échanges et la détection des alignements sur une grille. */
class GameMechanics(val field: GameField) {
    /** Échange le contenu des deux positions. */
    fun swapTiles(a: Position, b: Position) {
        val firstTile = field[a]
        field[a] = field[b]
        field[b] = firstTile
    }

    /** Remplace la case indiquée par un trou. */
    fun removeTile(position: Position) {
        field[position] = Tile.Hole
    }

    /** Renvoie la suite horizontale continue du même bonbon, de gauche à droite. */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> =
        getSurroundings(pos, horizontal = true)

    /** Renvoie la suite verticale continue du même bonbon, de haut en bas. */
    fun getVerticalSurroundings(pos: Position): List<TileCell> =
        getSurroundings(pos, horizontal = false)

    /** Indique si la position appartient à un alignement horizontal ou vertical d'au moins trois bonbons. */
    fun isInRowWithThree(pos: Position): Boolean =
        getHorizontalSurroundings(pos).size >= MIN_MATCH_SIZE ||
            getVerticalSurroundings(pos).size >= MIN_MATCH_SIZE

    /** Renvoie les alignements verticaux puis horizontaux passant par la position. */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        val vertical = getVerticalSurroundings(pos)
        val horizontal = getHorizontalSurroundings(pos)
        val connected = mutableListOf<TileCell>()
        if (vertical.size >= MIN_MATCH_SIZE) connected.addAll(vertical)
        if (horizontal.size >= MIN_MATCH_SIZE) connected.addAll(horizontal)
        return connected
    }

    /** Indique si l'échange voisin forme au moins un alignement par l'une des deux cases. */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (!isOnField(a) || !isOnField(b) || !areNeighbors(a, b)) return false
        if (!field[a].isTile() || !field[b].isTile()) return false

        fun tileAfterSwap(position: Position): Tile = when (position) {
            a -> field[b]
            b -> field[a]
            else -> field[position]
        }

        fun formsMatchAt(position: Position): Boolean {
            val tile = tileAfterSwap(position)
            if (!tile.isTile()) return false
            return alignedCount(position, tile, tileAfterSwap, 1, 0) >= MIN_MATCH_SIZE ||
                alignedCount(position, tile, tileAfterSwap, 0, 1) >= MIN_MATCH_SIZE
        }

        return formsMatchAt(a) || formsMatchAt(b)
    }

    /** Renvoie le premier déplacement possible vers un trou de la colonne. */
    fun getNextDropMove(column: Int): Move? {
        require(column in 0 until field.columnsSize) { "Colonne hors de la grille : $column" }
        for (targetRow in field.rowSize - 1 downTo 0) {
            if (!field[column, targetRow].isHole()) continue
            for (tileRow in targetRow - 1 downTo 0) {
                if (field[column, tileRow].isTile()) {
                    return Move(Position(column, targetRow), Position(column, tileRow))
                }
            }
        }
        return null
    }

    /** Déplace le bonbon vers le trou indiqué et vide sa case de départ. */
    fun move(move: Move) {
        val tile = field[move.tile]
        require(tile.isTile()) { "La case de départ ne contient pas de bonbon." }
        require(field[move.target].isHole()) { "La case d'arrivée n'est pas un trou." }
        field[move.target] = tile
        field[move.tile] = Tile.Hole
    }

    /** Fait tomber les bonbons d'une colonne jusqu'à ce qu'elle soit stable. */
    fun dropToGround(column: Int): List<Move> {
        val moves = mutableListOf<Move>()
        while (true) {
            val nextMove = getNextDropMove(column) ?: break
            move(nextMove)
            moves.add(nextMove)
        }
        return moves
    }

    /** Fait tomber les bonbons de toutes les colonnes, de gauche à droite. */
    fun dropAllToGround(): List<Move> {
        val moves = mutableListOf<Move>()
        for (column in 0 until field.columnsSize) {
            moves.addAll(dropToGround(column))
        }
        return moves
    }

    /** Renvoie les trous dans l'ordre des lignes puis des colonnes. */
    fun listEmptyCells(): List<Position> {
        val emptyCells = mutableListOf<Position>()
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                if (field[column, row].isHole()) emptyCells.add(Position(column, row))
            }
        }
        return emptyCells
    }

    /** Crée les insertions pour tous les trous, de la ligne la plus basse vers le haut. */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> =
        listEmptyCells()
            .sortedWith(compareByDescending<Position> { it.row }.thenBy { it.column })
            .map { position -> InsertMove(position, tileStore(position.column)) }

    /** Insère les bonbons aux positions indiquées. */
    fun insert(moves: List<InsertMove>) {
        moves.forEach { move ->
            require(field[move.target].isHole()) { "La case d'insertion n'est pas un trou." }
            require(move.tile.isTile()) { "Une insertion doit contenir un bonbon." }
            field[move.target] = move.tile
        }
    }

    private fun getSurroundings(pos: Position, horizontal: Boolean): List<TileCell> {
        val tile = field[pos]
        if (!tile.isTile()) return listOf(field.getTileCell(pos))

        val columnStep = if (horizontal) 1 else 0
        val rowStep = if (horizontal) 0 else 1
        var firstColumn = pos.column
        var firstRow = pos.row

        while (field[firstColumn - columnStep, firstRow - rowStep] == tile) {
            firstColumn -= columnStep
            firstRow -= rowStep
        }

        val result = mutableListOf<TileCell>()
        var column = firstColumn
        var row = firstRow
        while (field[column, row] == tile) {
            result += field.getTileCell(column, row)
            column += columnStep
            row += rowStep
        }
        return result
    }

    private fun isOnField(position: Position): Boolean =
        position.column in 0 until field.columnsSize && position.row in 0 until field.rowSize

    private fun areNeighbors(a: Position, b: Position): Boolean =
        (a.column == b.column && kotlin.math.abs(a.row - b.row) == 1) ||
            (a.row == b.row && kotlin.math.abs(a.column - b.column) == 1)

    private fun alignedCount(
        center: Position,
        tile: Tile,
        tileAt: (Position) -> Tile,
        columnStep: Int,
        rowStep: Int
    ): Int {
        var count = 1
        for (direction in listOf(-1, 1)) {
            var column = center.column + columnStep * direction
            var row = center.row + rowStep * direction
            while (column in 0 until field.columnsSize &&
                row in 0 until field.rowSize &&
                tileAt(Position(column, row)) == tile
            ) {
                count++
                column += columnStep * direction
                row += rowStep * direction
            }
        }
        return count
    }

    override fun toString(): String = field.toString()

    /** Déplacement d'un bonbon d'une case vers une autre. */
    data class Move(val target: Position, val tile: Position)

    /** Insertion d'un bonbon, ordonnée de la ligne la plus basse vers la plus haute. */
    data class InsertMove(val target: Position, val tile: Tile) : Comparable<InsertMove> {
        override fun compareTo(other: InsertMove): Int {
            val rowOrder = other.target.row.compareTo(target.row)
            return if (rowOrder != 0) rowOrder else target.column.compareTo(other.target.column)
        }
    }

    private companion object {
        const val MIN_MATCH_SIZE = 3
    }
}
