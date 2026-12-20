package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.view.*
import com.soywiz.korim.color.Colors
import com.soywiz.korim.format.readBitmap
import com.soywiz.korim.atlas.readAtlas
import com.soywiz.korim.text.defaultFont
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile

private val start = "[D,B,A,B,D]\n[B,E,C,A,B]\n[B,E,C,C,B]\n[C,C,E,C,D]\n[B,B,C,A,D]\n[A,C,B,E,E]\n[D,E,E,B,A]\n[E,D,A,E,C]\n[E,A,D,C,B]"
private val reserve = "[E,C,B,A,D]\n[D,A,E,C,B]"

suspend fun main() = Korge(width = 540, height = 960, virtualWidth = 810, virtualHeight = 1440, title = "Candy Crush") {
    val level = Level(start, reserve)
    val mechanics = GameMechanics(level.field)
    val atlas = resourcesVfs["images/candy_fruits.png"].readAtlas()
    val bg = resourcesVfs["images/background.png"].readBitmap()
    image(bg) { size(810, 1440) }
    val cell = 88.0
    val left = (810 - cell * 5) / 2
    val top = 250.0
    val sprites = Array(9) { row -> Array(5) { col ->
        val keys = listOf("apple", "banana", "lemon", "orange", "grape")
        image(atlas[keys[level.field[col, row].ordinal]]) {
            size(cell * .85, cell * .85); position(left + col * cell + cell * .075, top + row * cell + cell * .075)
        }
    } }
    val hud = text("42       A 18       C 22                                      0", textSize = 34.0, color = Colors.WHITE, font = defaultFont) { position(30, 55) }
    val grid = PositionGrid(left.toInt(), top.toInt(), 5, 9, cell.toInt())
    var busy = false
    var selected: PositionGrid.Position? = null
    fun redraw() { for (r in 0..8) for (c in 0..4) sprites[r][c].bitmap = atlas[listOf("apple", "banana", "lemon", "orange", "grape")[level.field[c, r].ordinal]] }
    fun refresh() { hud.text = "${level.movesRemaining}       A ${level.objectiveRemaining[Tile.A]}       C ${level.objectiveRemaining[Tile.C]}                                      ${level.score}" }
    for (r in 0..8) for (c in 0..4) sprites[r][c].onDown { if (!busy) selected = PositionGrid.Position(c, r) }
    sprites[0][0].stage?.onUp { }
    onUp { if (busy) return@onUp; val from = selected ?: return@onUp; selected = null
        val to = grid.getField(input.mouse.x.toInt(), input.mouse.y.toInt())
        if (!grid.isOnGrid(to) || kotlin.math.abs(from.column - to.column) + kotlin.math.abs(from.row - to.row) != 1) return@onUp
        if (!mechanics.isSwapAllowed(from, to)) return@onUp
        busy = true
        mechanics.swapTiles(from, to); level.finishTurn(); redraw(); refresh()
        var multiplier = 1
        while (true) {
            val matched = (mechanics.getConnectedTiles(from) + mechanics.getConnectedTiles(to)).distinctBy { it.position }
            if (matched.isEmpty()) break
            level.recordWave(matched.map { it.tile }, multiplier)
            matched.forEach { mechanics.removeTile(it.position) }; redraw()
            delay(180.milliseconds)
            mechanics.dropAllToGround()
            mechanics.insert(mechanics.getNewTileMoves { level.getNextTile(it) })
            redraw(); refresh(); multiplier++
        }
        busy = false
    }
}
