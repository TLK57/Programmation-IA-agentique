package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell

/**
 * Les actions et vérifications sur une grille de jeu.
 * Toutes les méthodes travaillent directement sur [field], sans copie.
 */
class GameMechanics(val field: GameField) {

    /**
     * Échange le contenu des cases [a] et [b].
     * Sans effet si l'une des deux positions est hors de la grille.
     */
    fun swapTiles(a: Position, b: Position) {
        val tileA = field[a]
        val tileB = field[b]
        if (tileA == Tile.OutOfSpace || tileB == Tile.OutOfSpace) return
        field[a] = tileB
        field[b] = tileA
    }

    /**
     * Vrai si l'échange de [a] et [b] est valide (EF-03) : les deux cases contiennent des bonbons
     * et, une fois échangés, au moins l'un des deux fait partie d'un alignement.
     * La grille est identique avant et après l'appel.
     */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (field[a].isNotTile() || field[b].isNotTile()) return false
        swapTiles(a, b)
        val allowed = isInRowWithThree(a) || isInRowWithThree(b)
        swapTiles(a, b)
        return allowed
    }

    /** Supprime le bonbon de [position] en y mettant un trou. */
    fun removeTile(position: Position) {
        field[position] = Tile.Hole
    }

    /**
     * Suite continue, sur la ligne de [pos], des bonbons du même type que celui de [pos] (case comprise),
     * triée de gauche à droite. Si la case n'est pas un bonbon, renvoie seulement cette case.
     */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> =
        getSurroundings(pos) { position, step -> Position(position.column + step, position.row) }

    /**
     * Suite continue, sur la colonne de [pos], des bonbons du même type que celui de [pos] (case comprise),
     * triée de haut en bas. Si la case n'est pas un bonbon, renvoie seulement cette case.
     */
    fun getVerticalSurroundings(pos: Position): List<TileCell> =
        getSurroundings(pos) { position, step -> Position(position.column, position.row + step) }

    /** Vrai si la case de [pos] fait partie d'un alignement horizontal ou vertical d'au moins 3 bonbons. */
    fun isInRowWithThree(pos: Position): Boolean =
        isAlignment(getHorizontalSurroundings(pos)) || isAlignment(getVerticalSurroundings(pos))

    /**
     * L'alignement vertical passant par [pos] (s'il compte au moins 3 bonbons), suivi de l'alignement horizontal
     * (même condition). Au croisement des deux, la case de [pos] apparaît deux fois. Vide s'il n'y a aucun alignement.
     */
    fun getConnectedTiles(pos: Position): List<TileCell> =
        listOf(getVerticalSurroundings(pos), getHorizontalSurroundings(pos))
            .filter { isAlignment(it) }
            .flatten()

    override fun toString(): String = field.toString()

    /**
     * Parcourt la grille depuis [pos] dans les deux sens d'un même axe ; [next] donne la position
     * située à `step` cases (step = -1 ou +1) de la position reçue.
     */
    private fun getSurroundings(pos: Position, next: (Position, Int) -> Position): List<TileCell> {
        val tile = field[pos]
        if (tile.isNotTile()) return listOf(field.getTileCell(pos))

        val before = generateSequence(next(pos, BACKWARD)) { next(it, BACKWARD) }
            .takeWhile { field[it] == tile }
            .toList()
            .reversed()
        val after = generateSequence(next(pos, FORWARD)) { next(it, FORWARD) }
            .takeWhile { field[it] == tile }
            .toList()
        return (before + pos + after).map { field.getTileCell(it) }
    }

    private fun isAlignment(cells: List<TileCell>): Boolean =
        cells.size >= MIN_ALIGNMENT_LENGTH && cells.first().tile.isTile()

    companion object {
        /** Nombre minimal de bonbons identiques consécutifs pour former un alignement. */
        const val MIN_ALIGNMENT_LENGTH = 3

        private const val BACKWARD = -1
        private const val FORWARD = 1
    }
}
