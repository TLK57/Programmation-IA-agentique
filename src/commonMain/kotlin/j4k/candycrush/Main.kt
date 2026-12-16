package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korio.file.std.resourcesVfs
import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onUp
import com.soywiz.korge.view.*
import com.soywiz.korau.sound.*
import com.soywiz.korim.bitmap.sliceWithSize
import com.soywiz.korim.format.readBitmap
import com.soywiz.korim.font.readBitmapFont
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlinx.coroutines.delay

/** Point d'entrée du jeu Candy Crush. */
suspend fun main() = Korge(
    title = "Candy Crush",
    width = 540,
    height = 960,
    virtualWidth = VIRTUAL_WIDTH,
    virtualHeight = VIRTUAL_HEIGHT
) {
    val background = resourcesVfs["images/background.png"].readBitmap()
    image(background).size(VIRTUAL_WIDTH.toDouble(), VIRTUAL_HEIGHT.toDouble())
    val candySheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
    val candyImages = mapOf(
        Tile.A to candySheet.sliceWithSize(3 * SPRITE_SIZE, 2 * SPRITE_SIZE, SPRITE_SIZE, SPRITE_SIZE),
        Tile.B to candySheet.sliceWithSize(2 * SPRITE_SIZE, SPRITE_SIZE, SPRITE_SIZE, SPRITE_SIZE),
        Tile.C to candySheet.sliceWithSize(4 * SPRITE_SIZE, 0, SPRITE_SIZE, SPRITE_SIZE),
        Tile.D to candySheet.sliceWithSize(4 * SPRITE_SIZE, SPRITE_SIZE, SPRITE_SIZE, SPRITE_SIZE),
        Tile.E to candySheet.sliceWithSize(0, 3 * SPRITE_SIZE, SPRITE_SIZE, SPRITE_SIZE)
    )
    val font = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
    val smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont()
    val settingsTexture = resourcesVfs["images/gui_settings.png"].readBitmap()
    val soundOnTexture = resourcesVfs["images/gui_sound_on.png"].readBitmap()
    val soundOffTexture = resourcesVfs["images/gui_sound_off.png"].readBitmap()
    val musicOnTexture = resourcesVfs["images/gui_music_on.png"].readBitmap()
    val musicOffTexture = resourcesVfs["images/gui_music_off.png"].readBitmap()
    val shuffleTexture = resourcesVfs["images/gui_shuffle.png"].readBitmap()
    val restartTexture = resourcesVfs["images/gui_restart.png"].readBitmap()
    val movesTexture = resourcesVfs["images/text_arrows_move.png"].readBitmap()
    val messageTexture = resourcesVfs["images/message_box.9.png"].readBitmap()
    val buttonTexture = resourcesVfs["images/button.9.png"].readBitmap()
    val music = resourcesVfs["music/monkey_drama.mp3"].readMusic()
    val effects = listOf("clear", "wrong_move", "multi_2", "multi_3", "multi_4", "multi_5", "multi_6")
        .associateWith { resourcesVfs["sounds/$it.mp3"].readSound() }
    val playingEffects = mutableListOf<SoundChannel>()
    var musicChannel: SoundChannel? = null

    val startingField = """
        [D,B,A,B,D]
        [B,E,C,A,B]
        [B,E,C,C,B]
        [C,C,E,C,D]
        [B,B,C,A,D]
        [A,C,B,E,E]
        [D,E,E,B,A]
        [E,D,A,E,C]
        [E,A,D,C,B]
    """.trimIndent()
    val reserve = """
        [E,C,B,A,D]
        [D,A,E,C,B]
    """.trimIndent()
    val session = GameSession(Level(startingField, reserve))
    var soundEnabled = true
    var musicEnabled = false
    var settingsOpen = false
    var locked = false
    var dragStart: Position? = null
    val gridX = (VIRTUAL_WIDTH - GRID_COLUMNS * CELL_SIZE) / 2.0
    val grid = container { xy(gridX, GRID_TOP.toDouble()) }
    val hud = container()
    val candyViews = mutableMapOf<Position, Image>()
    lateinit var refresh: () -> Unit
    lateinit var showSettings: () -> Unit

    fun drawGrid() {
        grid.removeChildren()
        candyViews.clear()
        for (row in 0 until session.level.field.rowSize) {
            for (column in 0 until session.level.field.columnsSize) {
                val sprite = candyImages[session.level.field[column, row]] ?: continue
                val position = Position(column, row)
                candyViews[position] = grid.image(sprite).xy(
                    column * CELL_SIZE + CELL_SIZE * 0.075,
                    row * CELL_SIZE + CELL_SIZE * 0.075
                ).size(CELL_SIZE * 0.85, CELL_SIZE * 0.85)
            }
        }
    }

    showSettings = {
        fun button(texture: com.soywiz.korim.bitmap.Bitmap, y: Int): Image =
            hud.image(texture).xy(710, y).size(65, 65)

        button(if (soundEnabled) soundOnTexture else soundOffTexture, 250).onClick {
            soundEnabled = !soundEnabled
            if (!soundEnabled) {
                playingEffects.forEach { it.stop() }
                playingEffects.clear()
            }
            refresh()
        }
        button(if (musicEnabled) musicOnTexture else musicOffTexture, 325).onClick {
            musicEnabled = !musicEnabled
            if (musicEnabled) musicChannel = music.play() else musicChannel?.stop()
            refresh()
        }
        button(shuffleTexture, 400).onClick {
            session.shuffle()
            refresh()
        }
        button(restartTexture, 475).onClick {
            session.restart()
            refresh()
        }
    }

    fun showHud() {
        hud.removeChildren()
        hud.image(movesTexture).xy(30, 30).size(55, 55)
        hud.text(session.remainingMoves.toString(), textSize = 34.0, font = smallFont).xy(92, 40)
        session.level.objectives.forEachIndexed { index, objective ->
            val sprite = candyImages[objective.tile]
            if (sprite != null) {
                hud.image(sprite).xy(35 + index * 155, 95).size(48, 48)
                hud.text(session.remainingFor(objective.tile).toString(), textSize = 34.0, font = smallFont)
                    .xy(90 + index * 155, 100)
            }
        }
        hud.text("SCORE ${session.score}", textSize = 37.0, font = font).xy(500, 35)
        hud.image(settingsTexture).xy(710, 175).size(65, 65).onClick {
            settingsOpen = !settingsOpen
            refresh()
        }
        if (settingsOpen) showSettings()
    }

    refresh = {
        drawGrid()
        showHud()
    }

    suspend fun playEffect(file: String) {
        if (soundEnabled) effects[file]?.play()?.let { playingEffects += it }
    }

    suspend fun animateSwap(a: Position, b: Position, keepSwapped: Boolean) {
        val first = candyViews[a] ?: return
        val second = candyViews[b] ?: return
        val firstX = first.x
        val firstY = first.y
        val secondX = second.x
        val secondY = second.y
        for (step in 1..SWAP_ANIMATION_STEPS) {
            val progress = step.toDouble() / SWAP_ANIMATION_STEPS
            first.x = firstX + (secondX - firstX) * progress
            first.y = firstY + (secondY - firstY) * progress
            second.x = secondX + (firstX - secondX) * progress
            second.y = secondY + (firstY - secondY) * progress
            delay(ANIMATION_FRAME_MILLIS)
        }
        if (keepSwapped) {
            candyViews[a] = second
            candyViews[b] = first
        } else {
            for (step in 1..SWAP_ANIMATION_STEPS) {
                val progress = 1.0 - step.toDouble() / SWAP_ANIMATION_STEPS
                first.x = firstX + (secondX - firstX) * progress
                first.y = firstY + (secondY - firstY) * progress
                second.x = secondX + (firstX - secondX) * progress
                second.y = secondY + (firstY - secondY) * progress
                delay(ANIMATION_FRAME_MILLIS)
            }
        }
    }

    suspend fun animateRemoval(positions: List<Position>) {
        val views = positions.mapNotNull { candyViews[it] }
        for (step in 1..REMOVE_ANIMATION_STEPS) {
            val alpha = 1.0 - step.toDouble() / REMOVE_ANIMATION_STEPS
            views.forEach { it.alpha = alpha }
            delay(ANIMATION_FRAME_MILLIS)
        }
    }

    fun showEndScreen() {
        val panel = container()
        panel.image(messageTexture).xy(115, 500).size(580, 350)
        val title = if (session.state == GameState.WON) "Bravo !" else "Perdu !"
        panel.text(title, textSize = 54.0, font = font).xy(300, 555)
        panel.image(buttonTexture).xy(205, 680).size(190, 65).onClick {
            session.restart()
            panel.removeFromParent()
            refresh()
        }
        panel.text("Rejouer", textSize = 31.0, font = smallFont).xy(248, 695)
        panel.image(buttonTexture).xy(415, 680).size(245, 65).onClick {
            session.shuffle()
            panel.removeFromParent()
            refresh()
        }
        panel.text("Nouvelle grille", textSize = 29.0, font = smallFont).xy(437, 696)
    }

    drawGrid()
    showHud()

    grid.onDown { event ->
        if (!locked && session.state == GameState.PLAYING) {
            val point = event.currentPosLocal
            val position = Position((point.x / CELL_SIZE).toInt(), (point.y / CELL_SIZE).toInt())
            dragStart = position.takeIf {
                it.column in 0 until GRID_COLUMNS && it.row in 0 until GRID_ROWS
            }
        }
    }
    grid.onUp { event ->
        val start = dragStart
        dragStart = null
        if (locked || session.state != GameState.PLAYING || start == null) return@onUp
        val point = event.currentPosLocal
        val end = Position((point.x / CELL_SIZE).toInt(), (point.y / CELL_SIZE).toInt())
        val deltaX = kotlin.math.abs(start.column - end.column)
        val deltaY = kotlin.math.abs(start.row - end.row)
        if (end.column !in 0 until GRID_COLUMNS || end.row !in 0 until GRID_ROWS ||
            deltaX + deltaY != 1
        ) return@onUp

        locked = true
        val containsCandies = session.level.field[start].isTile() && session.level.field[end].isTile()
        try {
            if (!containsCandies) return@onUp
            val allowed = GameMechanics(session.level.field).isSwapAllowed(start, end)
            if (!allowed) {
                animateSwap(start, end, keepSwapped = false)
                playEffect("wrong_move")
            } else {
                animateSwap(start, end, keepSwapped = true)
                val turn = session.playSwap(start, end)
                if (turn.waves.isNotEmpty()) animateRemoval(turn.waves.first().removed)
                playEffect("clear")
                turn.waves.drop(1).forEach { wave ->
                    playEffect("multi_${wave.multiplier.coerceAtMost(MAX_COMBO_SOUND_LEVEL)}")
                }
                refresh()
                if (session.state != GameState.PLAYING) showEndScreen()
            }
        } finally {
            locked = false
        }
    }
}

private const val VIRTUAL_WIDTH = 810
private const val VIRTUAL_HEIGHT = 1440
private const val GRID_COLUMNS = 5
private const val GRID_ROWS = 9
private const val CELL_SIZE = 125
private const val GRID_TOP = 265
private const val SPRITE_SIZE = 212
private const val SWAP_ANIMATION_STEPS = 6
private const val REMOVE_ANIMATION_STEPS = 8
private const val ANIMATION_FRAME_MILLIS = 25L
private const val MAX_COMBO_SOUND_LEVEL = 6
