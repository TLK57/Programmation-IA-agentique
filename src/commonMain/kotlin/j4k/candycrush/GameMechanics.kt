package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.*

/** Règles de manipulation et de résolution d'une grille. */
class GameMechanics(val field: GameField) {
    /** Échange deux cases valides. */
    fun swapTiles(a: Position, b: Position) { val t = field[a]; field[a] = field[b]; field[b] = t }
    /** Vérifie un échange sans en conserver les effets. */
    fun isSwapAllowed(a: Position, b: Position): Boolean {
        if (field[a].isNotTile() || field[b].isNotTile() || kotlin.math.abs(a.column-b.column)+kotlin.math.abs(a.row-b.row)!=1) return false
        swapTiles(a,b); val valid = isInRowWithThree(a) || isInRowWithThree(b); swapTiles(a,b); return valid
    }
    /** Vide une case. */
    fun removeTile(position: Position) { field[position] = Tile.Hole }
    /** Suite horizontale continue passant par la case. */
    fun getHorizontalSurroundings(pos: Position): List<TileCell> = surroundings(pos, true)
    /** Suite verticale continue passant par la case. */
    fun getVerticalSurroundings(pos: Position): List<TileCell> = surroundings(pos, false)
    private fun surroundings(p: Position, horizontal: Boolean): List<TileCell> {
        val type = field[p]; if (!type.isTile()) return listOf(field.getTileCell(p))
        val result = mutableListOf<Position>(); var x=p.column; var y=p.row
        while (field[x-(if(horizontal) 1 else 0), y-(if(horizontal) 0 else 1)] == type) { x-=if(horizontal) 1 else 0; y-=if(horizontal) 0 else 1 }
        while (field[x,y] == type) { result.add(Position(x,y)); x+=if(horizontal) 1 else 0; y+=if(horizontal) 0 else 1 }
        return result.map { field.getTileCell(it) }
    }
    /** Dit si cette case appartient à un alignement de trois ou plus. */
    fun isInRowWithThree(pos: Position) = getHorizontalSurroundings(pos).size >= 3 || getVerticalSurroundings(pos).size >= 3
    /** Alignements verticaux puis horizontaux passant par la case. */
    fun getConnectedTiles(pos: Position): List<TileCell> {
        if (!field[pos].isTile()) return emptyList()
        return getVerticalSurroundings(pos).takeIf { it.size >= 3 }.orEmpty() + getHorizontalSurroundings(pos).takeIf { it.size >= 3 }.orEmpty()
    }
    /** Prochain déplacement de chute dans une colonne. */
    fun getNextDropMove(column: Int): Move? {
        for (hole in field.rowSize-1 downTo 0) if (field[column,hole].isHole()) for (source in hole-1 downTo 0) if (field[column,source].isTile()) return Move(Position(column,hole),Position(column,source))
        return null
    }
    /** Déplace un bonbon dans un trou. */
    fun move(move: Move) { field[move.target] = field[move.tile]; field[move.tile] = Tile.Hole }
    /** Fait tomber une colonne jusqu'au sol. */
    fun dropToGround(column: Int): List<Move> { val result=mutableListOf<Move>(); while(true) { val m=getNextDropMove(column) ?: break; move(m); result.add(m) }; return result }
    /** Fait tomber toutes les colonnes de gauche à droite. */
    fun dropAllToGround(): List<Move> = (0 until field.columnsSize).flatMap { dropToGround(it) }
    /** Positions de tous les trous, ligne par ligne. */
    fun listEmptyCells(): List<Position> = (0 until field.rowSize).flatMap { y -> (0 until field.columnsSize).filter { field[it,y].isHole() }.map { Position(it,y) } }
    /** Prépare les insertions du bas vers le haut sans modifier la grille. */
    fun getNewTileMoves(tileStore: (Int) -> Tile): List<InsertMove> = listEmptyCells().map { InsertMove(it,tileStore(it.column)) }.sorted()
    /** Insère les bonbons prévus. */
    fun insert(moves: List<InsertMove>) { moves.forEach { field[it.target] = it.tile } }
    override fun toString() = field.toString()
    /** Déplacement d'une case vers une autre. */
    data class Move(val target: Position, val tile: Position)
    /** Insertion classée de la ligne la plus basse à la plus haute. */
    data class InsertMove(val target: Position, val tile: Tile) : Comparable<InsertMove> { override fun compareTo(other: InsertMove) = compareValuesBy(this, other, { -it.target.row }, { it.target.column }) }
}
