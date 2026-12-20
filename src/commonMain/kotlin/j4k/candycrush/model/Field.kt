package j4k.candycrush.model

import j4k.candycrush.math.PositionGrid.Position
import kotlin.random.Random

/** Contenu possible d'une case. */
enum class Tile { A, B, C, D, E, Wall, Hole, OutOfSpace;
    /** Vrai pour les cinq bonbons collectables. */
    fun isTile() = ordinal <= E.ordinal
    /** Vrai pour tout ce qui n'est pas un bonbon. */
    fun isNotTile() = !isTile()
    /** Vrai uniquement pour une case vide. */
    fun isHole() = this == Hole
    /** Nom compact de la case. */
    fun shortName() = when (this) { Wall -> "W"; Hole -> "H"; OutOfSpace -> "O"; else -> name }
    companion object {
        /** Convertit une lettre de notation en case. */
        fun getTile(shortName: String): Tile = when (shortName.trim().uppercase()) { "A" -> A; "B" -> B; "C" -> C; "D" -> D; "E" -> E; "W" -> Wall; "H" -> Hole; "O" -> OutOfSpace; else -> throw IllegalArgumentException("Case inconnue: $shortName") }
        /** Tire uniformément un bonbon parmi A à E. */
        fun randomTile(): Tile = values()[Random.nextInt(5)]
    }
}

/** Bonbon et coordonnées de sa case. */
data class TileCell(val tile: Tile, val position: Position)

/** Ligne mutable de cases. */
class Row {
    private val cells: MutableList<Tile>
    private val out: Boolean
    constructor(rowSize: Int) { require(rowSize >= 0); cells = MutableList(rowSize) { Tile.Hole }; out = false }
    constructor(vararg tiles: Tile) { cells = tiles.toMutableList(); out = false }
    private constructor() { cells = mutableListOf(); out = true }
    /** Lit une case, ou renvoie OutOfSpace hors ligne. */
    operator fun get(column: Int): Tile = if (out || column !in cells.indices) Tile.OutOfSpace else cells[column]
    /** Modifie une case si elle existe. */
    operator fun set(column: Int, tile: Tile) { if (!out && column in cells.indices) cells[column] = tile }
    /** Modifie une case avec sa notation lettre. */
    operator fun set(column: Int, tileShortName: String) = set(column, Tile.getTile(tileShortName))
    /** Nombre de cases de la ligne. */
    fun size() = cells.size
    override fun equals(other: Any?) = other is Row && cells == other.cells && out == other.out
    override fun hashCode() = 31 * cells.hashCode() + out.hashCode()
    override fun toString() = cells.joinToString(prefix = "[", postfix = "]") { it.shortName() }
    companion object { /** Ligne sentinelle utilisée pour les accès hors grille. */ fun outOfSpace() = Row() }
}

/** Grille mutable de bonbons et de trous. */
class GameField(val columnsSize: Int, val rowSize: Int) {
    private val rows = MutableList(rowSize) { Row(columnsSize) }
    init { require(columnsSize >= 0 && rowSize >= 0) }
    /** Lit une case par colonne puis ligne. */
    operator fun get(column: Int, row: Int): Tile = if (row !in rows.indices) Tile.OutOfSpace else rows[row][column]
    /** Lit une case par position. */
    operator fun get(position: Position) = get(position.column, position.row)
    /** Accède à une ligne modifiable. */
    operator fun get(row: Int): Row = getRow(row)
    /** Renvoie une ligne modifiable ou la sentinelle hors grille. */
    fun getRow(row: Int): Row = rows.getOrNull(row) ?: Row.outOfSpace()
    /** Modifie une case par position. */
    operator fun set(position: Position, value: Tile) { set(position.column, position.row, value) }
    /** Modifie une case par colonne puis ligne. */
    operator fun set(column: Int, row: Int, value: Tile) { if (row in rows.indices) rows[row][column] = value }
    /** Contenu d'une colonne du haut vers le bas. */
    fun getColumn(column: Int): List<Tile> { require(column in 0 until columnsSize); return rows.map { it[column] } }
    /** Cellule repérée par colonne et ligne. */
    fun getTileCell(column: Int = 0, row: Int = 0) = getTileCell(Position(column, row))
    /** Cellule repérée par position. */
    fun getTileCell(position: Position) = TileCell(get(position), position)
    /** Copie indépendante de la grille. */
    fun clone(): GameField = fromString(toString())
    override fun toString() = rows.joinToString("\n")
    companion object {
        /** Lit une grille depuis sa notation textuelle. */
        fun fromString(string: String): GameField {
            val parsed = string.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { line ->
                require(line.startsWith("[") && line.endsWith("]"))
                line.substring(1, line.length - 1).split(',').map { Tile.getTile(it) }
            }
            require(parsed.isNotEmpty() && parsed.all { it.size == parsed.first().size })
            val field = GameField(parsed.first().size, parsed.size)
            parsed.forEachIndexed { y, row -> row.forEachIndexed { x, tile -> field[x, y] = tile } }
            return field
        }
    }
}

/** Objectif de collecte d'un type de bonbon. */
data class TileObjective(val tile: Tile, val goal: Int)

/** Niveau et réserve consommée colonne par colonne du bas vers le haut. */
class Level(levelData: String, reserveData: String? = null, val moves: Int = 42, val objectives: List<TileObjective> = listOf(TileObjective(Tile.A, 18), TileObjective(Tile.C, 22))) {
    /** Grille initiale mutable. */
    val field: GameField = GameField.fromString(levelData)
    /** Réserve mutable, éventuellement absente. */
    val reserve: GameField? = reserveData?.let { GameField.fromString(it) }
    private val initialField = field.clone()
    private val initialReserve = reserve?.clone()
    /** Restaure la grille et la réserve à leur état de création. */
    fun reset() {
        for (row in 0 until field.rowSize) for (column in 0 until field.columnsSize) field[column, row] = initialField[column, row]
        if (reserve != null && initialReserve != null) {
            for (row in 0 until reserve.rowSize) for (column in 0 until reserve.columnsSize) reserve[column, row] = initialReserve[column, row]
        }
    }
    companion object {
        /** Crée le niveau officiel décrit dans le cahier des charges. */
        fun default() = Level(
            "[D,B,A,B,D]\n[B,E,C,A,B]\n[B,E,C,C,B]\n[C,C,E,C,D]\n[B,B,C,A,D]\n[A,C,B,E,E]\n[D,E,E,B,A]\n[E,D,A,E,C]\n[E,A,D,C,B]",
            "[E,C,B,A,D]\n[D,A,E,C,B]"
        )
    }
    /** Donne le prochain bonbon de la colonne. */
    fun getNextTile(column: Int): Tile {
        val source = reserve ?: return Tile.randomTile()
        require(column in 0 until source.columnsSize)
        for (row in source.rowSize - 1 downTo 0) if (source[column, row].isTile()) {
            val tile = source[column, row]
            for (y in row downTo 1) source[column, y] = source[column, y - 1]
            source[column, 0] = Tile.Hole
            return tile
        }
        return Tile.randomTile()
    }
}
