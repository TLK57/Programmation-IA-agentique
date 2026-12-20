package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/** Applique les règles de manipulation et de détection sur une grille. */
class GameMechanics(val field: GameField) {
    /** Échange le contenu de deux cases. */
    fun swapTiles(a: Position, b: Position) {
        val first = field[a]
        field[a] = field[b]
        field[b] = first
    }

    /** Remplace une case par un trou. */
    fun removeTile(position: Position) { field[position] = Tile.Hole }

    /** Renvoie la suite horizontale continue du même bonbon passant par la position. */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> {
        val tile = field[pos]
        if (!tile.isTile()) return listOf(field.getTileCell(pos))
        var left = pos.column
        var right = pos.column
        while (field[left - 1, pos.row] == tile) left--
        while (field[right + 1, pos.row] == tile) right++
        return (left..right).map { field.getTileCell(it, pos.row) }
    }

    /** Renvoie la suite verticale continue du même bonbon passant par la position. */
    fun getVerticalSurroundings(pos: Position): List<TileCell> {
        val tile = field[pos]
        if (!tile.isTile()) return listOf(field.getTileCell(pos))
        var top = pos.row
        var bottom = pos.row
        while (field[pos.column, top - 1] == tile) top--
        while (field[pos.column, bottom + 1] == tile) bottom++
        return (top..bottom).map { field.getTileCell(pos.column, it) }
    }

    /** Indique si la case appartient à un alignement d'au moins trois bonbons. */
    fun isInRowWithThree(pos: Position): Boolean = getHorizontalSurroundings(pos).size >= 3 || getVerticalSurroundings(pos).size >= 3

    /** Renvoie d'abord l'alignement vertical, puis l'horizontal, s'ils existent. */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        val vertical = getVerticalSurroundings(pos).takeIf { it.size >= 3 } ?: emptyList()
        val horizontal = getHorizontalSurroundings(pos).takeIf { it.size >= 3 } ?: emptyList()
        return vertical + horizontal
    }

    /** Vérifie qu'un échange voisin de bonbons crée un alignement passant par l'une des cases. */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (!field[a].isTile() || !field[b].isTile()) return false
        if (kotlin.math.abs(a.column - b.column) + kotlin.math.abs(a.row - b.row) != 1) return false
        swapTiles(a, b)
        val allowed = isInRowWithThree(a) || isInRowWithThree(b)
        swapTiles(a, b)
        return allowed
    }
}
