package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.view.*
import com.soywiz.korge.view.onClick
import com.soywiz.korim.color.Colors
import com.soywiz.korim.format.readBitmap
import com.soywiz.korim.bitmap.sliceWithSize
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile

private const val LEVEL = """
[D,B,A,B,D]
[B,E,C,A,B]
[B,E,C,C,B]
[C,C,E,C,D]
[B,B,C,A,D]
[A,C,B,E,E]
[D,E,E,B,A]
[E,D,A,E,C]
[E,A,D,C,B]
"""
private const val RESERVE = """
[E,C,B,A,D]
[D,A,E,C,B]
"""

/** Starts Candy Crush in a portrait KorGE window. */
suspend fun main() = Korge(width = 540, height = 960, virtualWidth = 810, virtualHeight = 1440, title = "Candy Crush") {
    val level = Level(LEVEL, RESERVE)
    val field = level.field
    val mechanics = GameMechanics(field)
    val progress = GameProgress(level.objectives, level.moves)
    val boardSize = 650
    val cell = boardSize / field.columnsSize
    val originX = (810 - boardSize) / 2
    val originY = 350
    val positions = PositionGrid(originX, originY, field.columnsSize, field.rowSize, cell)
    val bg = resourcesVfs["images/background.png"].readBitmap()
    image(bg).also { it.size(810, 1440) }
    val candies = resourcesVfs["images/candy_donuts.png"].readBitmap()
    val frames = mapOf(Tile.A to 13, Tile.B to 7, Tile.C to 4, Tile.D to 9, Tile.E to 15)
    var selected: PositionGrid.Position? = null
    var settingsOpen = false
    var soundOn = true
    var musicOn = false
    var terminal = false
    val labels = mutableListOf<Text>()
    val cells = mutableListOf<Image>()
    val status = text("", textSize = 40.0, color = Colors.WHITE).position(220, 1210)
    val counter = text("", textSize = 34.0, color = Colors.WHITE).position(40, 100)
    val objective = text("", textSize = 30.0, color = Colors.WHITE).position(40, 165)
    val scoreLabel = text("", textSize = 46.0, color = Colors.WHITE).position(610, 100)
    fun redraw() {
        cells.forEach { it.removeFromParent() }; cells.clear()
        for (row in 0 until field.rowSize) for (column in 0 until field.columnsSize) {
            val tile = field[column, row]
            val p = positions.getPosition(column, row)
            val frame = frames[tile]
            if (frame != null) {
                val sprite = candies.sliceWithSize((frame % 5) * 212, (frame / 5) * 212, 212, 212)
                cells += image(sprite).position(p.x + cell * .075, p.y + cell * .075).size(cell * .85, cell * .85).apply {
                    onClick {
                        if (!terminal) {
                            val here = PositionGrid.Position(column, row)
                            val first = selected
                            if (first == null) selected = here else {
                                selected = null
                                if (kotlin.math.abs(first.column-column)+kotlin.math.abs(first.row-row)==1) {
                                    if (mechanics.isSwapAllowed(first, here)) {
                                        mechanics.swapTiles(first, here); progress.spendMove()
                                        var multiplier = 1
                                        while (true) {
                                            val matches = mutableSetOf<PositionGrid.Position>()
                                            for (y in 0 until field.rowSize) for (x in 0 until field.columnsSize) {
                                                val pos = PositionGrid.Position(x,y)
                                                if (mechanics.isInRowWithThree(pos)) matches += pos
                                            }
                                            if (matches.isEmpty()) break
                                            val counts = matches.groupingBy { field[it] }.eachCount()
                                            progress.clearWave(counts, multiplier++)
                                            matches.forEach { mechanics.removeTile(it) }
                                            mechanics.dropAllToGround()
                                            mechanics.insert(mechanics.getNewTileMoves { level.getNextTile(it) })
                                        }
                                        terminal = progress.outcome() != GameProgress.Outcome.Playing
                                        status.text = when(progress.outcome()) { GameProgress.Outcome.Victory -> "Bravo !"; GameProgress.Outcome.Defeat -> "Perdu !"; else -> "" }
                                        redraw()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        counter.text = "${progress.movesLeft} coups"
        objective.text = "A ${progress.remainingGoals[Tile.A]}     C ${progress.remainingGoals[Tile.C]}"
        scoreLabel.text = "${progress.score}"
    }
    val gear = text("⚙", textSize = 54.0, color = Colors.WHITE).position(700, 210)
    gear.onClick { settingsOpen = !settingsOpen }
    val settings = text("Sons   Musique\nMelanger   Rejouer", textSize = 26.0, color = Colors.WHITE).position(565, 280)
    settings.visible = false
    settings.onClick {
        if (settingsOpen) { soundOn = !soundOn; musicOn = !musicOn }
    }
    gear.onClick { settingsOpen = !settingsOpen; settings.visible = settingsOpen }
    val replay = text("Rejouer", textSize = 30.0, color = Colors.WHITE).position(320, 1260)
    replay.onClick {
        for (y in 0 until field.rowSize) for (x in 0 until field.columnsSize) field[x,y] = Level(LEVEL, RESERVE).field[x,y]
        progress.reset(level.moves); terminal = false; status.text = ""; redraw()
    }
    redraw()
}
