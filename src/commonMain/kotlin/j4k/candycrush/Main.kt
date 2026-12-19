package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korio.file.std.resourcesVfs
import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onMove
import com.soywiz.korge.input.onOut
import com.soywiz.korge.input.onOver
import com.soywiz.korge.input.onUp
import com.soywiz.korge.view.*
import com.soywiz.korau.sound.*
import com.soywiz.korim.bitmap.slice
import com.soywiz.korim.format.readBitmap
import com.soywiz.korim.font.readBitmapFont
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlinx.coroutines.delay
import kotlin.math.floor

/** Point d'entrée du jeu Candy Crush. */
suspend fun main() = Korge(
    title = "Candy Crush",
    width = WINDOW_WIDTH,
    height = WINDOW_HEIGHT,
    virtualWidth = VIRTUAL_WIDTH,
    virtualHeight = VIRTUAL_HEIGHT
) {
    val background = resourcesVfs["images/background.png"].readBitmap()
    image(background).size(VIRTUAL_WIDTH.toDouble(), VIRTUAL_HEIGHT.toDouble())
    val candySheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
    val candyImages = loadCandyImages(candySheet)
    val font = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
    val smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont()
    val settingsTexture = resourcesVfs["images/gui_settings.png"].readBitmap()
    val soundOnTexture = resourcesVfs["images/gui_sound_on.png"].readBitmap()
    val soundOffTexture = resourcesVfs["images/gui_sound_off.png"].readBitmap()
    val musicOnTexture = resourcesVfs["images/gui_music_on.png"].readBitmap()
    val musicOffTexture = resourcesVfs["images/gui_music_off.png"].readBitmap()
    val shuffleTexture = resourcesVfs["images/gui_shuffle.png"].readBitmap()
    val restartTexture = resourcesVfs["images/gui_restart.png"].readBitmap()
    val settingsHoverTexture = resourcesVfs["images/gui_settings_hover.png"].readBitmap()
    val settingsClickTexture = resourcesVfs["images/gui_settings_on.png"].readBitmap()
    val shuffleHoverTexture = resourcesVfs["images/gui_shuffle_hover.png"].readBitmap()
    val shuffleClickTexture = resourcesVfs["images/gui_shuffle_click.png"].readBitmap()
    val restartHoverTexture = resourcesVfs["images/gui_restart_hover.png"].readBitmap()
    val restartClickTexture = resourcesVfs["images/gui_restart_click.png"].readBitmap()
    val movesTexture = resourcesVfs["images/text_arrows_move.png"].readBitmap()
    val messageTexture = resourcesVfs["images/message_box.9.png"].readBitmap()
    val buttonTexture = resourcesVfs["images/button.9.png"].readBitmap()
    val music = resourcesVfs["music/monkey_drama.mp3"].readMusic()
    val secondMusic = resourcesVfs["music/monkey_island_puzzler.mp3"].readMusic()
    val musicTracks = listOf(music, secondMusic)
    val effects = listOf("clear", "wrong_move", "multi_2", "multi_3", "multi_4", "multi_5", "multi_6")
        .associateWith { resourcesVfs["sounds/$it.mp3"].readSound() }
    val dropSound = resourcesVfs["sounds/drop_ground.mp3"].readSound()
    val playingEffects = mutableListOf<SoundChannel>()
    var musicChannel: SoundChannel? = null
    var musicGeneration = 0

    val session = GameSession(Level(Level.DEFAULT_FIELD_DATA, Level.DEFAULT_RESERVE_DATA))
    var soundEnabled = true
    var musicEnabled = false
    var settingsOpen = false
    var locked = false
    var turnGeneration = 0
    var dragStart: Position? = null
    var dragOriginX = 0.0
    var dragOriginY = 0.0
    val gridX = (VIRTUAL_WIDTH - GRID_COLUMNS * CELL_SIZE) / 2.0
    val grid = container { xy(gridX, GRID_TOP.toDouble()) }
    val hud = container()
    val gridView = CandyGridView(grid, session.level.field, candyImages)
    val effectsLayer = container()
    val animations = CandyAnimations(
        grid = grid,
        candyViews = gridView.candyViews,
        candyImages = candyImages,
        gridX = gridX,
        currentGeneration = { turnGeneration },
        createText = { text, size -> effectsLayer.text(text, textSize = size, font = font) }
    )
    var endScreenPanel: View? = null
    var shownScore = session.score
    var shownMoves = session.remainingMoves
    var shownObjectives = session.level.objectives.associate { it.tile to session.remainingFor(it.tile) }
    lateinit var refresh: () -> Unit
    lateinit var showSettings: () -> Unit
    lateinit var showHud: () -> Unit
    lateinit var showEndScreen: () -> Unit
    lateinit var dismissEndScreen: () -> Unit

    fun resetBoard(shuffle: Boolean) {
        turnGeneration++
        locked = false
        dragStart = null
        playingEffects.forEach { it.stop() }
        playingEffects.clear()
        effectsLayer.removeChildren()
        if (shuffle) session.shuffle() else session.restart()
        dismissEndScreen()
        refresh()
    }

    fun button(
        texture: com.soywiz.korim.bitmap.Bitmap,
        hoverTexture: com.soywiz.korim.bitmap.Bitmap,
        clickTexture: com.soywiz.korim.bitmap.Bitmap,
        x: Int,
        y: Int
    ): Image {
        val view = hud.image(texture).xy(x, y).size(SETTINGS_BUTTON_SIZE, SETTINGS_BUTTON_SIZE)
        view.onOver { view.bitmap = hoverTexture.slice() }
        view.onOut { view.bitmap = texture.slice() }
        view.onDown { view.bitmap = clickTexture.slice() }
        view.onUp { view.bitmap = hoverTexture.slice() }
        return view
    }

    showSettings = {
        button(
            if (soundEnabled) soundOnTexture else soundOffTexture,
            if (soundEnabled) soundOnTexture else soundOffTexture,
            if (soundEnabled) soundOnTexture else soundOffTexture,
            SETTINGS_MENU_X,
            SOUND_BUTTON_Y
        ).onClick {
            soundEnabled = !soundEnabled
            if (!soundEnabled) {
                playingEffects.forEach { it.stop() }
                playingEffects.clear()
            }
            showHud()
        }
        button(
            if (musicEnabled) musicOnTexture else musicOffTexture,
            if (musicEnabled) musicOnTexture else musicOffTexture,
            if (musicEnabled) musicOnTexture else musicOffTexture,
            SETTINGS_MENU_X,
            MUSIC_BUTTON_Y
        ).onClick {
            musicEnabled = !musicEnabled
            musicGeneration++
            val generation = musicGeneration
            if (!musicEnabled) {
                musicChannel?.stop()
                musicChannel = null
            }
            showHud()
            if (musicEnabled) {
                var trackIndex = 0
                while (musicEnabled && generation == musicGeneration) {
                    val channel = musicTracks[trackIndex].play()
                    musicChannel = channel
                    while (musicEnabled && generation == musicGeneration && channel.current < channel.total) {
                        delay(MUSIC_POLL_MILLIS)
                    }
                    if (musicEnabled && generation == musicGeneration) {
                        trackIndex = (trackIndex + 1) % musicTracks.size
                    }
                }
            }
        }
        button(shuffleTexture, shuffleHoverTexture, shuffleClickTexture, SETTINGS_MENU_X, SHUFFLE_BUTTON_Y).onClick {
            resetBoard(shuffle = true)
        }
        button(restartTexture, restartHoverTexture, restartClickTexture, SETTINGS_MENU_X, RESTART_BUTTON_Y).onClick {
            resetBoard(shuffle = false)
        }
    }

    showHud = {
        hud.removeChildren()
        hud.image(movesTexture).xy(MOVES_ICON_X, MOVES_ICON_Y).size(MOVES_ICON_SIZE, MOVES_ICON_SIZE)
        hud.text(shownMoves.toString(), textSize = HUD_TEXT_SIZE, font = smallFont).xy(MOVES_TEXT_X, MOVES_TEXT_Y)
        session.level.objectives.forEachIndexed { index, objective ->
            val sprite = candyImages[objective.tile]
            if (sprite != null) {
                hud.image(sprite).xy(
                    OBJECTIVE_ICON_X + index * OBJECTIVE_SPACING,
                    OBJECTIVE_ICON_Y
                ).size(OBJECTIVE_ICON_SIZE, OBJECTIVE_ICON_SIZE)
                hud.text((shownObjectives[objective.tile] ?: 0).toString(), textSize = HUD_TEXT_SIZE, font = smallFont)
                    .xy(OBJECTIVE_TEXT_X + index * OBJECTIVE_SPACING, OBJECTIVE_TEXT_Y)
            }
        }
        hud.text("SCORE $shownScore", textSize = SCORE_TEXT_SIZE, font = font).xy(SCORE_TEXT_X, SCORE_TEXT_Y)
        button(settingsTexture, settingsHoverTexture, settingsClickTexture, SETTINGS_MENU_X, SETTINGS_BUTTON_Y).onClick {
            settingsOpen = !settingsOpen
            refresh()
        }
        if (settingsOpen) showSettings()
    }

    refresh = {
        shownScore = session.score
        shownMoves = session.remainingMoves
        shownObjectives = session.level.objectives.associate { it.tile to session.remainingFor(it.tile) }
        gridView.draw()
        showHud()
    }

    suspend fun playEffect(file: String) {
        if (soundEnabled) {
            playingEffects.removeAll { it.current >= it.total }
            effects[file]?.play()?.let { playingEffects += it }
        }
    }

    suspend fun processDrop(end: Position) {
        val start = dragStart
        dragStart = null
        if (locked || session.state != GameState.PLAYING || start == null) return
        val deltaX = kotlin.math.abs(start.column - end.column)
        val deltaY = kotlin.math.abs(start.row - end.row)
        if (end.column !in 0 until GRID_COLUMNS || end.row !in 0 until GRID_ROWS ||
            deltaX + deltaY != 1
        ) return

        locked = true
        val generation = turnGeneration
        val containsCandies = session.level.field[start].isTile() && session.level.field[end].isTile()
        try {
            if (!containsCandies) return
            if (!GameMechanics(session.level.field).isSwapAllowed(start, end)) {
                animations.swap(start, end, keepSwapped = false, generation = generation)
                if (turnGeneration != generation) return
                playEffect("wrong_move")
                return
            }

            animations.swap(start, end, keepSwapped = true, generation = generation)
            if (turnGeneration != generation) return
            val turn = session.playSwap(start, end)
            shownMoves = turn.remainingMoves
            showHud()
            turn.waves.forEachIndexed { index, wave ->
                animations.removal(wave.removed, generation)
                if (turnGeneration != generation) return
                shownScore = wave.scoreAfterWave
                shownObjectives = wave.remainingObjectives
                showHud()
                playEffect(
                    if (index == 0) "clear"
                    else "multi_${wave.multiplier.coerceAtMost(MAX_COMBO_SOUND_LEVEL)}"
                )
                animations.drop(wave.dropMoves, generation)
                if (turnGeneration != generation) return
                if (wave.dropMoves.isNotEmpty() && soundEnabled) {
                    playingEffects += dropSound.play()
                }
                animations.insertion(wave.insertions, generation)
                if (turnGeneration != generation) return
                animations.waveMessage(wave, generation)
                if (turnGeneration != generation) return
            }
            shownScore = turn.score
            shownObjectives = session.level.objectives.associate { it.tile to session.remainingFor(it.tile) }
            showHud()
            if (session.state != GameState.PLAYING) showEndScreen()
        } finally {
            if (turnGeneration == generation) locked = false
        }
    }

    dismissEndScreen = {
        endScreenPanel?.removeFromParent()
        endScreenPanel = null
    }

    showEndScreen = {
        val panel = container()
        endScreenPanel = panel
        panel.image(messageTexture)
            .xy(END_PANEL_X, END_PANEL_Y)
            .size(END_PANEL_WIDTH, END_PANEL_HEIGHT)
        val title = if (session.state == GameState.WON) "Bravo !" else "Perdu !"
        panel.text(title, textSize = END_TITLE_SIZE, font = font).xy(END_TITLE_X, END_TITLE_Y)
        panel.image(buttonTexture)
        .xy(REPLAY_BUTTON_X, END_BUTTON_Y)
        .size(REPLAY_BUTTON_WIDTH, END_BUTTON_HEIGHT)
        .onClick {
            session.restart()
            dismissEndScreen()
            refresh()
        }
        panel.text("Rejouer", textSize = END_BUTTON_TEXT_SIZE, font = smallFont)
            .xy(REPLAY_LABEL_X, END_BUTTON_LABEL_Y)
        panel.image(buttonTexture)
            .xy(NEW_GRID_BUTTON_X, END_BUTTON_Y)
            .size(NEW_GRID_BUTTON_WIDTH, END_BUTTON_HEIGHT)
            .onClick {
                session.shuffle()
                dismissEndScreen()
                refresh()
            }
        panel.text("Nouvelle grille", textSize = NEW_GRID_TEXT_SIZE, font = smallFont)
            .xy(NEW_GRID_LABEL_X, NEW_GRID_LABEL_Y)
    }

    gridView.draw()
    showHud()

    grid.onDown { event ->
        if (!locked && session.state == GameState.PLAYING) {
            val point = event.currentPosLocal
            dragOriginX = point.x
            dragOriginY = point.y
            val position = gridPosition(point.x, point.y)
            dragStart = position.takeIf {
                it.column in 0 until GRID_COLUMNS && it.row in 0 until GRID_ROWS
            }
        }
    }
    grid.onMove { event ->
        if (dragStart != null) {
            val point = event.currentPosLocal
            if (kotlin.math.abs(point.x - dragOriginX) >= CELL_SIZE ||
                kotlin.math.abs(point.y - dragOriginY) >= CELL_SIZE
            ) {
                processDrop(gridPosition(point.x, point.y))
            }
        }
    }
    grid.onUp { event ->
        val point = event.currentPosLocal
        processDrop(gridPosition(point.x, point.y))
    }
}

private const val VIRTUAL_WIDTH = 810
private const val VIRTUAL_HEIGHT = 1440
private const val WINDOW_WIDTH = 540
private const val WINDOW_HEIGHT = 960
private const val GRID_COLUMNS = 5
private const val GRID_ROWS = 9
internal const val CELL_SIZE = 125
internal const val GRID_TOP = 265
internal const val CANDY_SCALE = 0.85
private const val SETTINGS_BUTTON_SIZE = 65
private const val SETTINGS_MENU_X = 710
private const val SETTINGS_BUTTON_Y = 175
private const val SOUND_BUTTON_Y = 250
private const val MUSIC_BUTTON_Y = 325
private const val SHUFFLE_BUTTON_Y = 400
private const val RESTART_BUTTON_Y = 475
private const val MOVES_ICON_X = 30
private const val MOVES_ICON_Y = 30
private const val MOVES_ICON_SIZE = 55
private const val MOVES_TEXT_X = 92
private const val MOVES_TEXT_Y = 40
private const val OBJECTIVE_ICON_X = 35
private const val OBJECTIVE_ICON_Y = 95
private const val OBJECTIVE_ICON_SIZE = 48
private const val OBJECTIVE_TEXT_X = 90
private const val OBJECTIVE_TEXT_Y = 100
private const val OBJECTIVE_SPACING = 155
private const val HUD_TEXT_SIZE = 34.0
private const val SCORE_TEXT_X = 500
private const val SCORE_TEXT_Y = 35
private const val SCORE_TEXT_SIZE = 37.0
private const val POINTS_TEXT_SIZE = 40.0
internal const val COMBO_TEXT_X = 570
internal const val COMBO_TEXT_Y = 110
internal const val COMBO_TEXT_SIZE = 64.0
private const val END_PANEL_X = 115
private const val END_PANEL_Y = 500
private const val END_PANEL_WIDTH = 580
private const val END_PANEL_HEIGHT = 350
private const val END_TITLE_X = 300
private const val END_TITLE_Y = 555
private const val END_TITLE_SIZE = 54.0
private const val END_BUTTON_Y = 680
private const val END_BUTTON_HEIGHT = 65
private const val REPLAY_BUTTON_X = 205
private const val REPLAY_BUTTON_WIDTH = 190
private const val REPLAY_LABEL_X = 248
private const val END_BUTTON_LABEL_Y = 695
private const val END_BUTTON_TEXT_SIZE = 31.0
private const val NEW_GRID_BUTTON_X = 415
private const val NEW_GRID_BUTTON_WIDTH = 245
private const val NEW_GRID_LABEL_X = 437
private const val NEW_GRID_LABEL_Y = 696
private const val NEW_GRID_TEXT_SIZE = 29.0
private const val MAX_COMBO_SOUND_LEVEL = 6
private const val MUSIC_POLL_MILLIS = 100L

internal fun tileX(column: Int): Double = column * CELL_SIZE + CELL_SIZE * CANDY_INSET

internal fun tileY(row: Number): Double = row.toDouble() * CELL_SIZE + CELL_SIZE * CANDY_INSET

private fun gridPosition(x: Double, y: Double): Position =
    Position(floor(x / CELL_SIZE).toInt(), floor(y / CELL_SIZE).toInt())

internal const val CANDY_INSET = 0.075
