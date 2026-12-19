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
import com.soywiz.korim.bitmap.sliceWithSize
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
    var turnGeneration = 0
    var dragStart: Position? = null
    var dragOriginX = 0.0
    var dragOriginY = 0.0
    val gridX = (VIRTUAL_WIDTH - GRID_COLUMNS * CELL_SIZE) / 2.0
    val grid = container { xy(gridX, GRID_TOP.toDouble()) }
    val hud = container()
    val candyViews = mutableMapOf<Position, Image>()
    val effectsLayer = container()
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

    fun button(
        texture: com.soywiz.korim.bitmap.Bitmap,
        hoverTexture: com.soywiz.korim.bitmap.Bitmap,
        clickTexture: com.soywiz.korim.bitmap.Bitmap,
        x: Int,
        y: Int
    ): Image {
        val view = hud.image(texture).xy(x, y).size(65, 65)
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
            710,
            250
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
            710,
            325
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
        button(shuffleTexture, shuffleHoverTexture, shuffleClickTexture, 710, 400).onClick {
            resetBoard(shuffle = true)
        }
        button(restartTexture, restartHoverTexture, restartClickTexture, 710, 475).onClick {
            resetBoard(shuffle = false)
        }
    }

    showHud = {
        hud.removeChildren()
        hud.image(movesTexture).xy(30, 30).size(55, 55)
        hud.text(shownMoves.toString(), textSize = 34.0, font = smallFont).xy(92, 40)
        session.level.objectives.forEachIndexed { index, objective ->
            val sprite = candyImages[objective.tile]
            if (sprite != null) {
                hud.image(sprite).xy(35 + index * 155, 95).size(48, 48)
                hud.text((shownObjectives[objective.tile] ?: 0).toString(), textSize = 34.0, font = smallFont)
                    .xy(90 + index * 155, 100)
            }
        }
        hud.text("SCORE $shownScore", textSize = 37.0, font = font).xy(500, 35)
        button(settingsTexture, settingsHoverTexture, settingsClickTexture, 710, 175).onClick {
            settingsOpen = !settingsOpen
            refresh()
        }
        if (settingsOpen) showSettings()
    }

    refresh = {
        shownScore = session.score
        shownMoves = session.remainingMoves
        shownObjectives = session.level.objectives.associate { it.tile to session.remainingFor(it.tile) }
        drawGrid()
        showHud()
    }

    suspend fun playEffect(file: String) {
        if (soundEnabled) {
            playingEffects.removeAll { it.current >= it.total }
            effects[file]?.play()?.let { playingEffects += it }
        }
    }

    suspend fun animateSwap(a: Position, b: Position, keepSwapped: Boolean, generation: Int) {
        val first = candyViews[a] ?: return
        val second = candyViews[b] ?: return
        val firstX = first.x
        val firstY = first.y
        val secondX = second.x
        val secondY = second.y
        for (step in 1..SWAP_ANIMATION_STEPS) {
            if (generation != turnGeneration) return
            val progress = step.toDouble() / SWAP_ANIMATION_STEPS
            first.x = firstX + (secondX - firstX) * progress
            first.y = firstY + (secondY - firstY) * progress
            second.x = secondX + (firstX - secondX) * progress
            second.y = secondY + (firstY - secondY) * progress
            delay(ANIMATION_FRAME_MILLIS)
        }
        if (generation != turnGeneration) return
        if (keepSwapped) {
            candyViews[a] = second
            candyViews[b] = first
        } else {
            for (step in 1..SWAP_ANIMATION_STEPS) {
                if (generation != turnGeneration) return
                val progress = 1.0 - step.toDouble() / SWAP_ANIMATION_STEPS
                first.x = firstX + (secondX - firstX) * progress
                first.y = firstY + (secondY - firstY) * progress
                second.x = secondX + (firstX - secondX) * progress
                second.y = secondY + (firstY - secondY) * progress
                delay(ANIMATION_FRAME_MILLIS)
            }
        }
    }

    suspend fun animateRemoval(positions: List<Position>, generation: Int) {
        val views = positions.mapNotNull { candyViews[it] }
        for (step in 1..REMOVE_ANIMATION_STEPS) {
            if (turnGeneration != generation) return
            val alpha = 1.0 - step.toDouble() / REMOVE_ANIMATION_STEPS
            views.forEach { it.alpha = alpha }
            delay(ANIMATION_FRAME_MILLIS)
        }
        if (turnGeneration != generation) return
        positions.forEach { position -> candyViews.remove(position)?.removeFromParent() }
    }

    suspend fun animateDrop(moves: List<Move>, generation: Int) {
        val occupancy = candyViews.toMutableMap()
        val startingPositions = mutableMapOf<Image, Position>()
        val endingPositions = mutableMapOf<Image, Position>()
        moves.forEach { move ->
            val candy = occupancy.remove(move.tile) ?: return@forEach
            if (candy !in startingPositions) startingPositions[candy] = move.tile
            occupancy[move.target] = candy
            endingPositions[candy] = move.target
        }
        val longestDrop = startingPositions.keys.maxOfOrNull { candy ->
            kotlin.math.abs(endingPositions.getValue(candy).row - startingPositions.getValue(candy).row)
        } ?: 0
        val steps = longestDrop * DROP_STEPS_PER_ROW
        for (step in 1..steps) {
            if (turnGeneration != generation) return
            startingPositions.forEach { (candy, from) ->
                val to = endingPositions.getValue(candy)
                val progress = step.toDouble() / steps
                candy.x = tileX(from.column) + (tileX(to.column) - tileX(from.column)) * progress
                candy.y = tileY(from.row) + (tileY(to.row) - tileY(from.row)) * progress
            }
            delay(ANIMATION_FRAME_MILLIS)
        }
        if (turnGeneration != generation) return
        candyViews.clear()
        candyViews.putAll(occupancy)
    }

    suspend fun animateInsertions(insertions: List<InsertMove>, generation: Int) {
        val countsByColumn = insertions.groupingBy { it.target.column }.eachCount()
        val insertIndex = mutableMapOf<Int, Int>()
        val startingRows = mutableMapOf<Image, Double>()
        val targetRows = mutableMapOf<Image, Int>()
        val views = mutableListOf<Image>()
        insertions.forEach { insertion ->
            val column = insertion.target.column
            val count = countsByColumn.getValue(column)
            val indexFromBottom = insertIndex[column] ?: 0
            insertIndex[column] = indexFromBottom + 1
            val startRow = -(count - indexFromBottom).toDouble()
            val sprite = candyImages[insertion.tile] ?: return@forEach
            val view = grid.image(sprite).xy(
                tileX(column),
                tileY(startRow.toInt())
            ).size(CELL_SIZE * 0.85, CELL_SIZE * 0.85)
            view.alpha = 0.0
            candyViews[insertion.target] = view
            startingRows[view] = startRow
            targetRows[view] = insertion.target.row
            views += view
        }
        val longestDrop = views.maxOfOrNull { targetRows.getValue(it) - startingRows.getValue(it) } ?: 0.0
        val steps = (longestDrop * FILL_STEPS_PER_ROW).toInt().coerceAtLeast(1)
        for (step in 1..steps) {
            if (turnGeneration != generation) return
            views.forEach { candy ->
                val distance = targetRows.getValue(candy) - startingRows.getValue(candy)
                val progress = (step.toDouble() / (distance * FILL_STEPS_PER_ROW)).coerceAtMost(1.0)
                candy.y = tileY(startingRows.getValue(candy)) +
                    (tileY(targetRows.getValue(candy)) - tileY(startingRows.getValue(candy))) * progress
                candy.alpha = progress
            }
            delay(ANIMATION_FRAME_MILLIS)
        }
    }

    suspend fun showWaveMessages(wave: WaveResult, generation: Int) {
        val centerColumn = wave.removed.map { it.column }.average()
        val centerRow = wave.removed.map { it.row }.average()
        val pointsLabel = effectsLayer.text("+${wave.points}", textSize = 40.0, font = font).xy(
            gridX + centerColumn * CELL_SIZE,
            GRID_TOP + centerRow * CELL_SIZE
        )
        val comboLabel = if (wave.multiplier > 1) {
            effectsLayer.text("x${wave.multiplier}", textSize = 64.0, font = font).xy(570, 110)
        } else {
            null
        }
        val duration = if (comboLabel == null) POINTS_ANIMATION_STEPS else COMBO_ANIMATION_STEPS
        for (step in 1..duration) {
            if (turnGeneration != generation) return
            val pointsProgress = (step.toDouble() / POINTS_ANIMATION_STEPS).coerceAtMost(1.0)
            pointsLabel.y = GRID_TOP + centerRow * CELL_SIZE - POINTS_RISE_PIXELS * pointsProgress
            pointsLabel.alpha = 1.0 - pointsProgress
            comboLabel?.alpha = (1.0 - step.toDouble() / COMBO_ANIMATION_STEPS).coerceAtLeast(0.0)
            delay(ANIMATION_FRAME_MILLIS)
        }
        pointsLabel.removeFromParent()
        comboLabel?.removeFromParent()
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
                animateSwap(start, end, keepSwapped = false, generation = generation)
                if (turnGeneration != generation) return
                playEffect("wrong_move")
                return
            }

            animateSwap(start, end, keepSwapped = true, generation = generation)
            if (turnGeneration != generation) return
            val turn = session.playSwap(start, end)
            shownMoves = turn.remainingMoves
            showHud()
            turn.waves.forEachIndexed { index, wave ->
                animateRemoval(wave.removed, generation)
                if (turnGeneration != generation) return
                shownScore = wave.scoreAfterWave
                shownObjectives = wave.remainingObjectives
                showHud()
                playEffect(
                    if (index == 0) "clear"
                    else "multi_${wave.multiplier.coerceAtMost(MAX_COMBO_SOUND_LEVEL)}"
                )
                animateDrop(wave.dropMoves, generation)
                if (turnGeneration != generation) return
                if (wave.dropMoves.isNotEmpty() && soundEnabled) {
                    playingEffects += dropSound.play()
                }
                animateInsertions(wave.insertions, generation)
                if (turnGeneration != generation) return
                showWaveMessages(wave, generation)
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
        panel.image(messageTexture).xy(115, 500).size(580, 350)
        val title = if (session.state == GameState.WON) "Bravo !" else "Perdu !"
        panel.text(title, textSize = 54.0, font = font).xy(300, 555)
        panel.image(buttonTexture).xy(205, 680).size(190, 65).onClick {
            session.restart()
            dismissEndScreen()
            refresh()
        }
        panel.text("Rejouer", textSize = 31.0, font = smallFont).xy(248, 695)
        panel.image(buttonTexture).xy(415, 680).size(245, 65).onClick {
            session.shuffle()
            dismissEndScreen()
            refresh()
        }
        panel.text("Nouvelle grille", textSize = 29.0, font = smallFont).xy(437, 696)
    }

    drawGrid()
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
private const val GRID_COLUMNS = 5
private const val GRID_ROWS = 9
private const val CELL_SIZE = 125
private const val GRID_TOP = 265
private const val SPRITE_SIZE = 212
private const val SWAP_ANIMATION_STEPS = 6
private const val REMOVE_ANIMATION_STEPS = 8
private const val ANIMATION_FRAME_MILLIS = 25L
private const val MAX_COMBO_SOUND_LEVEL = 6
private const val DROP_STEPS_PER_ROW = 20
private const val FILL_STEPS_PER_ROW = 10
private const val POINTS_ANIMATION_STEPS = 40
private const val COMBO_ANIMATION_STEPS = 60
private const val POINTS_RISE_PIXELS = 60
private const val MUSIC_POLL_MILLIS = 100L

private fun tileX(column: Int): Double = column * CELL_SIZE + CELL_SIZE * 0.075

private fun tileY(row: Number): Double = row.toDouble() * CELL_SIZE + CELL_SIZE * 0.075

private fun gridPosition(x: Double, y: Double): Position =
    Position(floor(x / CELL_SIZE).toInt(), floor(y / CELL_SIZE).toInt())
