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
     * Renvoie la notation textuelle de la grille [field].
     */
    override fun toString(): String = field.toString()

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
