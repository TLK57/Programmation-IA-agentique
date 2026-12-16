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

    /**
     * En parcourant la colonne [column] du bas vers le haut, trouve le premier trou puis le premier bonbon
     * situé au-dessus. Renvoie le déplacement de ce bonbon vers ce trou, ou `null` s'il n'y a rien à faire tomber.
     */
    fun getNextDropMove(column: Int): Move? {
        val bottomUp = (field.rowSize - 1 downTo 0).map { Position(column, it) }
        val holeIndex = bottomUp.indexOfFirst { field[it].isHole() }
        if (holeIndex < 0) return null
        val tile = bottomUp.drop(holeIndex + 1).firstOrNull { field[it].isTile() } ?: return null
        return Move(target = bottomUp[holeIndex], tile = tile)
    }

    /** Met le bonbon de `move.tile` dans `move.target`, et un trou à la place de `move.tile`. */
    fun move(move: Move) {
        field[move.target] = field[move.tile]
        field[move.tile] = Tile.Hole
    }

    /**
     * Fait tomber les bonbons de la colonne [column] jusqu'à ce qu'aucun ne repose sur un trou (EF-10).
     * Renvoie les déplacements effectués, dans l'ordre.
     */
    fun dropToGround(column: Int): List<Move> =
        generateSequence { getNextDropMove(column)?.also { move(it) } }.toList()

    /** Fait tomber les bonbons de toutes les colonnes, de gauche à droite, et renvoie les déplacements effectués. */
    fun dropAllToGround(): List<Move> = (0 until field.columnsSize).flatMap { dropToGround(it) }

    /** Positions de tous les trous de la grille, ligne par ligne de haut en bas, puis de gauche à droite. */
    fun listEmptyCells(): List<Position> =
        (0 until field.rowSize).flatMap { row ->
            (0 until field.columnsSize).map { column -> Position(column, row) }
        }.filter { field[it].isHole() }

    /**
     * Un [InsertMove] par trou, de la ligne la plus basse à la plus haute (EF-12). Le bonbon de chaque insertion
     * est demandé à [tileStore] avec la colonne du trou, dans cet ordre. Ne modifie pas la grille.
     */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> =
        listEmptyCells()
            .sortedWith(BOTTOM_ROW_FIRST)
            .map { InsertMove(target = it, tile = tileStore(it.column)) }

    /** Place le bonbon de chaque insertion à sa position cible. */
    fun insert(moves: List<InsertMove>) {
        moves.forEach { field[it.target] = it.tile }
    }

    override fun toString(): String = field.toString()

    /**
     * Déplacement d'un bonbon lors d'une chute.
     * Attention à l'ordre : [target] est la case d'arrivée (le trou), [tile] la case de départ du bonbon.
     */
    data class Move(val target: Position, val tile: Position)

    /**
     * Insertion d'un nouveau bonbon [tile] dans la case [target] lors du remplissage.
     * L'ordre naturel range les insertions de la ligne la plus basse à la plus haute (puis de gauche à droite).
     */
    data class InsertMove(val target: Position, val tile: Tile) : Comparable<InsertMove> {
        override fun compareTo(other: InsertMove): Int = BOTTOM_ROW_FIRST.compare(target, other.target)
    }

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

        /** Ordre de remplissage : la ligne la plus basse d'abord, puis de gauche à droite. */
        private val BOTTOM_ROW_FIRST: Comparator<Position> =
            compareByDescending<Position> { it.row }.thenBy { it.column }
    }
}

/** Raccourci pour [GameMechanics.Move], utilisable aussi sans préfixe dans le paquet `j4k.candycrush`. */
typealias Move = GameMechanics.Move

/** Raccourci pour [GameMechanics.InsertMove], utilisable aussi sans préfixe dans le paquet `j4k.candycrush`. */
typealias InsertMove = GameMechanics.InsertMove
