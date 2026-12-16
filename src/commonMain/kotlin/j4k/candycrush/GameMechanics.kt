package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlin.math.abs

/** Longueur minimale d'un alignement (règle du match 3). */
const val MIN_ALIGNMENT: Int = 3

/**
 * Les actions et vérifications élémentaires sur une grille : échange, alignements, chute, remplissage.
 * Toutes les méthodes travaillent directement sur [field] (aucune copie).
 */
class GameMechanics(val field: GameField) {

    /** Déplacement d'un bonbon de la case [tile] vers la case [target] (le trou). */
    data class Move(val target: Position, val tile: Position)

    /**
     * Insertion d'un nouveau bonbon [tile] dans la case [target]. L'ordre naturel range les insertions
     * de la ligne la plus basse à la plus haute (puis de gauche à droite).
     */
    data class InsertMove(val target: Position, val tile: Tile) : Comparable<InsertMove> {
        override fun compareTo(other: InsertMove): Int =
            compareValuesBy(this, other, { -it.target.row }, { it.target.column })
    }

    /** Échange le contenu des cases [a] et [b]. */
    fun swapTiles(a: Position, b: Position) {
        val tileA = field[a]
        field[a] = field[b]
        field[b] = tileA
    }

    /**
     * Vrai si l'échange de [a] et [b] est valide (EF-03) : deux cases voisines contenant des bonbons,
     * et au moins l'un des deux bonbons forme un alignement une fois échangé. La grille n'est pas modifiée.
     */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (!areNeighbours(a, b) || field[a].isNotTile() || field[b].isNotTile()) return false
        swapTiles(a, b)
        val allowed = isInRowWithThree(a) || isInRowWithThree(b)
        swapTiles(a, b)
        return allowed
    }

    /** Vrai si [a] et [b] partagent un côté (ni diagonale, ni distance de 2 cases ou plus). */
    fun areNeighbours(a: Position, b: Position): Boolean =
        abs(a.column - b.column) + abs(a.row - b.row) == 1

    /** Met un trou à la [position] donnée. */
    fun removeTile(position: Position) {
        field[position] = Tile.Hole
    }

    /**
     * Suite continue, sur la ligne de [pos], de bonbons du même type que celui de [pos] (case comprise),
     * triée de gauche à droite. Pour une case qui n'est pas un bonbon, renvoie seulement cette case.
     */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> =
        getSurroundings(pos, columnStep = 1, rowStep = 0)

    /**
     * Suite continue, sur la colonne de [pos], de bonbons du même type que celui de [pos] (case comprise),
     * triée de haut en bas. Pour une case qui n'est pas un bonbon, renvoie seulement cette case.
     */
    fun getVerticalSurroundings(pos: Position): List<TileCell> =
        getSurroundings(pos, columnStep = 0, rowStep = 1)

    private fun getSurroundings(pos: Position, columnStep: Int, rowStep: Int): List<TileCell> {
        val tile = field[pos]
        if (tile.isNotTile()) return listOf(field.getTileCell(pos))
        var start = pos
        while (field[start.column - columnStep, start.row - rowStep] == tile) {
            start = Position(start.column - columnStep, start.row - rowStep)
        }
        val cells = mutableListOf<TileCell>()
        var current = start
        while (field[current] == tile) {
            cells += field.getTileCell(current)
            current = Position(current.column + columnStep, current.row + rowStep)
        }
        return cells
    }

    /** Vrai si la case de [pos] fait partie d'un alignement horizontal ou vertical d'au moins 3 bonbons. */
    fun isInRowWithThree(pos: Position): Boolean = getConnectedTiles(pos).isNotEmpty()

    /**
     * L'alignement vertical passant par [pos] (s'il compte au moins 3 cases) suivi de l'alignement
     * horizontal passant par [pos] (même condition). Vide si aucun alignement ou si la case n'est pas un bonbon.
     */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        if (field[pos].isNotTile()) return emptyList()
        val vertical = getVerticalSurroundings(pos).takeIf { it.size >= MIN_ALIGNMENT }.orEmpty()
        val horizontal = getHorizontalSurroundings(pos).takeIf { it.size >= MIN_ALIGNMENT }.orEmpty()
        return vertical + horizontal
    }

    /**
     * En parcourant la colonne [column] du bas vers le haut, trouve le premier trou puis le premier bonbon
     * au-dessus ; renvoie le déplacement de ce bonbon vers ce trou, ou `null` s'il n'y a rien à faire tomber.
     */
    fun getNextDropMove(column: Int): Move? {
        val holeRow = (field.rowSize - 1 downTo 0).firstOrNull { field[column, it].isHole() } ?: return null
        val tileRow = (holeRow - 1 downTo 0).firstOrNull { field[column, it].isTile() } ?: return null
        return Move(target = Position(column, holeRow), tile = Position(column, tileRow))
    }

    /** Met le bonbon de `move.tile` dans `move.target`, et un trou en `move.tile`. */
    fun move(move: Move) {
        field[move.target] = field[move.tile]
        field[move.tile] = Tile.Hole
    }

    /** Fait tomber les bonbons de la colonne [column] (EF-10) et renvoie les déplacements effectués, dans l'ordre. */
    fun dropToGround(column: Int): List<Move> {
        val moves = mutableListOf<Move>()
        while (true) {
            val next = getNextDropMove(column) ?: break
            move(next)
            moves += next
        }
        return moves
    }

    /** Fait tomber les bonbons de toutes les colonnes, de gauche à droite, et renvoie les déplacements effectués. */
    fun dropAllToGround(): List<Move> = (0 until field.columnsSize).flatMap { dropToGround(it) }

    /** Positions de tous les trous de la grille, ligne par ligne de haut en bas, de gauche à droite. */
    fun listEmptyCells(): List<Position> = field.positions().filter { field[it].isHole() }

    /**
     * Un [InsertMove] par trou, de la ligne la plus basse à la plus haute ; le bonbon de chaque insertion
     * est demandé à [tileStore] (avec la colonne du trou) dans cet ordre (EF-12). Ne modifie pas la grille.
     */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> =
        listEmptyCells()
            .sortedWith(compareBy({ -it.row }, { it.column }))
            .map { InsertMove(it, tileStore(it.column)) }

    /** Place chaque bonbon de [moves] dans sa case cible. */
    fun insert(moves: List<InsertMove>) {
        moves.forEach { field[it.target] = it.tile }
    }

    /** Positions de tous les bonbons qui font partie d'un alignement, sur toute la grille. */
    fun findAllAlignedPositions(): Set<Position> =
        field.positions().filter { isInRowWithThree(it) }.toSet()

    /** Notation texte de la grille. */
    override fun toString(): String = field.toString()
}
