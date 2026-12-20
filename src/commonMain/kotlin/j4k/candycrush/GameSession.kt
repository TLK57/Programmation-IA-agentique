package j4k.candycrush

import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.*

/** Résultat d'un coup entièrement résolu. */
data class TurnResult(val points: Int, val waveMultipliers: List<Int>, val status: GameStatus)
/** État terminal ou actif du niveau. */
enum class GameStatus { PLAYING, WON, LOST }

/** Moteur testable des coups, vagues, objectifs et score. */
class GameSession(val level: Level, private val tileStore: (Int) -> Tile = { level.getNextTile(it) }) {
    val mechanics = GameMechanics(level.field)
    var score = 0; private set
    var movesLeft = level.moves; private set
    val collected = mutableMapOf<Tile, Int>()
    var status = GameStatus.PLAYING; private set
    private var multiplier = 1
    /** Tente un échange puis résout intégralement les vagues si le coup est valide. */
    fun play(a: Position, b: Position): TurnResult? {
        if (status != GameStatus.PLAYING || !mechanics.isSwapAllowed(a,b)) return null
        // EF-18: a combo multiplier belongs to one move only.
        multiplier = 1
        mechanics.swapTiles(a,b); movesLeft--
        var matches = (mechanics.getConnectedTiles(a) + mechanics.getConnectedTiles(b)).distinctBy { it.position }
        val initialLines = mutableSetOf<String>()
        for (position in listOf(a,b)) {
            if (mechanics.getHorizontalSurroundings(position).size >= 3) initialLines.add("H${position.row}")
            if (mechanics.getVerticalSurroundings(position).size >= 3) initialLines.add("V${position.column}")
        }
        multiplier = maxOf(multiplier, if (initialLines.size > 1) 2 else 1)
        val used = mutableListOf<Int>(); var points = 0
        while (matches.isNotEmpty()) {
            matches.forEach { cell -> collected[cell.tile] = (collected[cell.tile] ?: 0) + 1; mechanics.removeTile(cell.position) }
            val wavePoints = matches.size * POINTS_PER_CANDY * multiplier; score += wavePoints; points += wavePoints; used.add(multiplier)
            mechanics.dropAllToGround(); mechanics.insert(mechanics.getNewTileMoves(tileStore))
            matches = (0 until level.field.rowSize).flatMap { y -> (0 until level.field.columnsSize).flatMap { x -> mechanics.getConnectedTiles(Position(x,y)) } }.distinctBy { it.position }
            if (matches.isNotEmpty()) multiplier++
        }
        status = if (level.objectives.all { (collected[it.tile] ?: 0) >= it.goal }) GameStatus.WON else if (movesLeft == 0) GameStatus.LOST else GameStatus.PLAYING
        return TurnResult(points, used, status)
    }
    /** Redémarre avec la grille d'origine et sa réserve. */
    fun reset() { score=0; movesLeft=level.moves; collected.clear(); status=GameStatus.PLAYING }
    companion object { /** Points gagnés par bonbon et par unité de multiplicateur. */ const val POINTS_PER_CANDY = 20 }
}
