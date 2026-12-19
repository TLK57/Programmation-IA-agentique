package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korge.animate.*
import com.soywiz.korge.input.keys
import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.touch
import com.soywiz.korge.tween.*
import com.soywiz.korge.view.*
import com.soywiz.klock.milliseconds
import com.soywiz.klock.seconds
import com.soywiz.korev.Key
import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.SoundChannel
import com.soywiz.korau.sound.readMusic
import com.soywiz.korau.sound.readSound
import com.soywiz.korio.async.delay
import com.soywiz.korio.async.launchImmediately
import com.soywiz.korma.geom.Point
import com.soywiz.korma.interpolation.Easing
import com.soywiz.korim.color.RGBA
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korim.format.readBitmap
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlin.math.abs
import kotlin.math.floor

private const val VIRTUAL_WIDTH = 810.0
private const val VIRTUAL_HEIGHT = 1440.0
private const val FIELD_TOP = 250.0
private const val FIELD_COLUMNS = 5
private const val FIELD_ROWS = 9
private const val CANDY_SHEET_CELL = 212
private const val DEBUG_SHEET_CELL = 212

/** Lance la scène principale du jeu Candy Crush. */
suspend fun main() = Korge(
    width = 540,
    height = 960,
    virtualWidth = VIRTUAL_WIDTH.toInt(),
    virtualHeight = VIRTUAL_HEIGHT.toInt(),
    title = "Candy Crush"
) {
    val background = resourcesVfs["images/background.png"].readBitmap()
    val candySheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
    val debugSheet = resourcesVfs["images/test_fruits.png"].readBitmap()
    val moveIcon = resourcesVfs["images/text_arrows_move.png"].readBitmap()
    val settingsIcon = resourcesVfs["images/gui_settings.png"].readBitmap()
    val settingsOpenIcon = resourcesVfs["images/gui_settings_on.png"].readBitmap()
    val soundOnIcon = resourcesVfs["images/gui_sound_on.png"].readBitmap()
    val soundOffIcon = resourcesVfs["images/gui_sound_off.png"].readBitmap()
    val musicOnIcon = resourcesVfs["images/gui_music_on.png"].readBitmap()
    val musicOffIcon = resourcesVfs["images/gui_music_off.png"].readBitmap()
    val shuffleIcon = resourcesVfs["images/gui_shuffle.png"].readBitmap()
    val restartIcon = resourcesVfs["images/gui_restart.png"].readBitmap()
    val endButtonBitmap = resourcesVfs["images/button.png"].readBitmap()
    val font = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
    val clearSound = resourcesVfs["sounds/clear.mp3"].readSound()
    val wrongSound = resourcesVfs["sounds/wrong_move.mp3"].readSound()
    val dropSound = resourcesVfs["sounds/drop_ground.mp3"].readSound()
    val comboSounds = (2..6).map { multiplier ->
        resourcesVfs["sounds/multi_$multiplier.mp3"].readSound()
    }
    val musicTracks = listOf(
        resourcesVfs["music/monkey_drama.mp3"].readMusic(),
        resourcesVfs["music/monkey_island_puzzler.mp3"].readMusic()
    )
    val game = GameSession(Level.defaultLevel())
    val mechanics = GameMechanics(game.level.field)
    val stage = this

    image(background) {
        size(VIRTUAL_WIDTH, VIRTUAL_HEIGHT)
        position(0.0, 0.0)
    }

    val gridTileSize = minOf(
        (VIRTUAL_WIDTH - 100.0) / FIELD_COLUMNS,
        (VIRTUAL_HEIGHT - FIELD_TOP - 40.0) / FIELD_ROWS
    )
    val gridLeft = (VIRTUAL_WIDTH - gridTileSize * FIELD_COLUMNS) / 2.0
    val candySize = gridTileSize * 0.85
    val sprites = Array(game.level.field.rowSize) {
        arrayOfNulls<Sprite>(game.level.field.columnsSize)
    }
    for (row in 0 until game.level.field.rowSize) {
        for (column in 0 until game.level.field.columnsSize) {
            val tile = game.level.field[column, row]
            if (tile.isTile()) {
                sprites[row][column] = addCandy(
                    candySheet,
                    tile,
                    gridLeft + column * gridTileSize + (gridTileSize - candySize) / 2.0,
                    FIELD_TOP + row * gridTileSize + (gridTileSize - candySize) / 2.0,
                    candySize
                )
            }
        }
    }

    image(moveIcon) {
        size(52.0, 52.0)
        position(55.0, 32.0)
    }
    val movesLabel = text(game.movesRemaining.toString(), 42.0, HUD_COLOR, font).position(55.0, 83.0)

    val objectiveLabels = game.objectives.mapIndexed { index, objective ->
        val x = 200.0 + index * 138.0
        addCandy(candySheet, objective.tile, x, 35.0, 58.0)
        text(objective.remaining.toString(), 42.0, HUD_COLOR, font).position(x - 2.0, 83.0)
    }

    val scoreLabel = text(game.score.toString(), 56.0, HUD_COLOR, font).position(625.0, 28.0)
    var isAnimating = false
    var soundEnabled = true
    var musicEnabled = false
    var menuOpen = false
    var debugMode = false
    val effectChannels = mutableListOf<SoundChannel>()
    var musicChannel: SoundChannel? = null
    var musicGeneration = 0

    val settingsButton = image(settingsIcon) {
        size(68.0, 68.0)
        position(725.0, 8.0)
    }
    val settingsOpenButton = image(settingsOpenIcon) {
        size(68.0, 68.0)
        position(725.0, 8.0)
        visible = false
    }

    val settingsMenu = container {
        visible = false
    }
    val soundOnButton = settingsMenu.image(soundOnIcon) {
        size(64.0, 64.0)
        position(727.0, 84.0)
    }
    val soundOffButton = settingsMenu.image(soundOffIcon) {
        size(64.0, 64.0)
        position(727.0, 84.0)
        visible = false
    }
    val musicOffButton = settingsMenu.image(musicOffIcon) {
        size(64.0, 64.0)
        position(727.0, 156.0)
    }
    val musicOnButton = settingsMenu.image(musicOnIcon) {
        size(64.0, 64.0)
        position(727.0, 156.0)
        visible = false
    }
    val shuffleButton = settingsMenu.image(shuffleIcon) {
        size(64.0, 64.0)
        position(727.0, 228.0)
    }
    val restartButton = settingsMenu.image(restartIcon) {
        size(64.0, 64.0)
        position(727.0, 300.0)
    }

    val positionGrid = PositionGrid(
        x = gridLeft.toInt(),
        y = FIELD_TOP.toInt(),
        columns = FIELD_COLUMNS,
        rows = FIELD_ROWS,
        tileSize = gridTileSize.toInt()
    )

    fun pointToCell(point: Point): Position = Position(
        floor((point.x - gridLeft) / gridTileSize).toInt(),
        floor((point.y - FIELD_TOP) / gridTileSize).toInt()
    )

    fun cellX(position: Position): Double =
        gridLeft + position.column * gridTileSize + (gridTileSize - candySize) / 2.0

    fun cellY(position: Position): Double =
        FIELD_TOP + position.row * gridTileSize + (gridTileSize - candySize) / 2.0

    fun updateHud(scoreValue: Int, moveCount: Int, objectives: List<GameSession.ObjectiveProgress>) {
        scoreLabel.text = scoreValue.toString()
        movesLabel.text = moveCount.toString()
        objectives.forEachIndexed { index, progress ->
            objectiveLabels[index].text = progress.remaining.toString()
        }
    }

    fun playSound(sound: Sound) {
        if (soundEnabled) {
            stage.launchImmediately {
                val channel = sound.play()
                effectChannels.add(channel)
                delay(sound.length.coerceAtLeast(1.milliseconds))
                effectChannels.remove(channel)
            }
        }
    }

    fun playCombo(multiplier: Int) {
        playSound(comboSounds[(multiplier - 2).coerceIn(0, comboSounds.lastIndex)])
    }

    fun stopMusic() {
        musicEnabled = false
        musicGeneration++
        musicChannel?.stop()
        musicChannel = null
    }

    fun startMusic() {
        if (musicEnabled) return
        musicEnabled = true
        val generation = ++musicGeneration
        stage.launchImmediately {
            var trackIndex = 0
            while (musicEnabled && generation == musicGeneration) {
                val track = musicTracks[trackIndex]
                val channel = track.play()
                musicChannel = channel
                delay(track.length.coerceAtLeast(2.seconds))
                channel.stop()
                if (generation == musicGeneration) musicChannel = null
                trackIndex = (trackIndex + 1) % musicTracks.size
            }
        }
    }

    fun redrawGrid() {
        for (row in sprites.indices) {
            for (column in sprites[row].indices) {
                sprites[row][column]?.removeFromParent()
                sprites[row][column] = null
                val tile = game.level.field[column, row]
                if (tile.isTile()) {
                    sprites[row][column] = addCandy(
                        candySheet,
                        tile,
                        cellX(Position(column, row)),
                        cellY(Position(column, row)),
                        candySize,
                        if (debugMode) debugSheet else null
                    )
                }
            }
        }
    }

    var finishOverlay: Container? = null

    fun closeFinishOverlay() {
        finishOverlay?.removeFromParent()
        finishOverlay = null
    }

    fun resetForReplay() {
        if (isAnimating) return
        game.replay()
        closeFinishOverlay()
        menuOpen = false
        settingsMenu.visible = false
        settingsButton.visible = true
        settingsOpenButton.visible = false
        redrawGrid()
        updateHud(game.score, game.movesRemaining, game.objectives)
    }

    fun resetForNewGrid() {
        if (isAnimating) return
        game.newGrid()
        closeFinishOverlay()
        menuOpen = false
        settingsMenu.visible = false
        settingsButton.visible = true
        settingsOpenButton.visible = false
        redrawGrid()
        updateHud(game.score, game.movesRemaining, game.objectives)
    }

    fun showFinishOverlay() {
        if (finishOverlay != null) return
        menuOpen = false
        settingsMenu.visible = false
        settingsButton.visible = false
        settingsOpenButton.visible = false
        val overlay = container {
            solidRect(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, RGBA(0, 0, 0, 150))
            roundRect(640.0, 470.0, 24.0, fill = RGBA(246, 239, 230)) {
                position(85.0, 485.0)
            }
            text(
                if (game.outcome == GameSession.Outcome.Victory) "Bravo !" else "Perdu !",
                72.0,
                HUD_COLOR,
                font
            ).position(250.0, 520.0)
        }
        finishOverlay = overlay

        fun addEndButton(y: Double, label: String, action: () -> Unit) {
            val button = overlay.image(endButtonBitmap) {
                size(330.0, 104.0)
                position(240.0, y)
            }
            overlay.text(label, 48.0, RGBA(255, 230, 160), font).position(305.0, y + 24.0)
            button.onClick { action() }
        }

        addEndButton(650.0, "Rejouer") { resetForReplay() }
        addEndButton(790.0, "Nouvelle grille") { resetForNewGrid() }
    }

    settingsButton.onClick {
        menuOpen = !menuOpen
        settingsMenu.visible = menuOpen
        settingsButton.visible = !menuOpen
        settingsOpenButton.visible = menuOpen
    }
    settingsOpenButton.onClick {
        menuOpen = false
        settingsMenu.visible = false
        settingsButton.visible = true
        settingsOpenButton.visible = false
    }

    soundOnButton.onClick {
        soundEnabled = false
        effectChannels.forEach { it.stop() }
        effectChannels.clear()
        soundOnButton.visible = false
        soundOffButton.visible = true
    }
    soundOffButton.onClick {
        soundEnabled = true
        soundOffButton.visible = false
        soundOnButton.visible = true
    }
    musicOffButton.onClick {
        musicOnButton.visible = true
        musicOffButton.visible = false
        startMusic()
    }
    musicOnButton.onClick {
        musicOnButton.visible = false
        musicOffButton.visible = true
        stopMusic()
    }
    shuffleButton.onClick { resetForNewGrid() }
    restartButton.onClick { resetForReplay() }

    stage.keys {
        down {
            if (isAnimating) return@down
            when (it.key) {
            Key.P -> println(game.level.field)
            Key.D -> {
                debugMode = !debugMode
                redrawGrid()
            }
            Key.S -> resetForNewGrid()
            Key.R -> resetForReplay()
            else -> Unit
            }
        }
    }

    val dragInput = DragInput(
        stage,
        gridTileSize,
        { !isAnimating && game.outcome == GameSession.Outcome.InProgress }
    ) { startPoint, endPoint ->
        if (isAnimating || game.outcome != GameSession.Outcome.InProgress) return@DragInput
        val start = pointToCell(startPoint)
        val end = pointToCell(endPoint)
        if (!positionGrid.isOnGrid(start) || !positionGrid.isOnGrid(end)) return@DragInput
        if (start == end || abs(start.column - end.column) + abs(start.row - end.row) != 1) {
            return@DragInput
        }

        val firstSprite = sprites[start.row][start.column] ?: return@DragInput
        val secondSprite = sprites[end.row][end.column] ?: return@DragInput
        if (isAnimating) return@DragInput
        isAnimating = true

        if (!mechanics.isSwapAllowed(start, end)) {
            playSound(wrongSound)
            stage.launchImmediately {
                stage.animate {
                    parallel {
                        moveTo(firstSprite, cellX(end), cellY(end), 0.2.seconds, Easing.LINEAR)
                        moveTo(secondSprite, cellX(start), cellY(start), 0.2.seconds, Easing.LINEAR)
                    }
                    parallel {
                        moveTo(firstSprite, cellX(start), cellY(start), 0.2.seconds, Easing.LINEAR)
                        moveTo(secondSprite, cellX(end), cellY(end), 0.2.seconds, Easing.LINEAR)
                    }
                    block { isAnimating = false }
                }
            }
            return@DragInput
        }

        val waves = game.playSwap(start, end)
        if (waves.isEmpty()) {
            isAnimating = false
            return@DragInput
        }
        movesLabel.text = game.movesRemaining.toString()
        stage.launchImmediately {
            stage.animate {
                parallel {
                    moveTo(firstSprite, cellX(end), cellY(end), 0.2.seconds, Easing.LINEAR)
                    moveTo(secondSprite, cellX(start), cellY(start), 0.2.seconds, Easing.LINEAR)
                }
                block {
                    sprites[start.row][start.column] = secondSprite
                    sprites[end.row][end.column] = firstSprite
                }

                waves.forEach { wave ->
                    playSound(clearSound)
                    if (wave.multiplier > 1) playCombo(wave.multiplier)

                    val removedSprites = wave.removedTiles.mapNotNull { cell ->
                        sprites[cell.position.row][cell.position.column]?.also {
                            sprites[cell.position.row][cell.position.column] = null
                        }
                    }
                    val middle = wave.removedTiles[wave.removedTiles.size / 2].position
                    val pointsPopup = text("+${wave.points}", 42.0, HUD_COLOR, font)
                        .position(cellX(middle), cellY(middle))

                    parallel {
                        removedSprites.forEach { sprite ->
                            alpha(sprite, 0.0, time = 200.milliseconds, easing = Easing.EASE_IN)
                        }
                        moveTo(pointsPopup, pointsPopup.x, pointsPopup.y - 60.0, 1.seconds, Easing.LINEAR)
                        alpha(pointsPopup, 0.0, time = 1.seconds, easing = Easing.LINEAR)
                    }
                    block {
                        removedSprites.forEach { it.removeFromParent() }
                        pointsPopup.removeFromParent()
                        updateHud(wave.scoreTotal, game.movesRemaining, wave.objectives)
                    }

                    val movingSprites = wave.dropMoves.mapNotNull { move ->
                        val sprite = sprites[move.tile.row][move.tile.column] ?: return@mapNotNull null
                        sprites[move.tile.row][move.tile.column] = null
                        sprites[move.target.row][move.target.column] = sprite
                        Triple(sprite, move.target, abs(move.target.row - move.tile.row).coerceAtLeast(1))
                    }
                    parallel {
                        movingSprites.forEach { (sprite, target, distance) ->
                            moveTo(
                                sprite,
                                cellX(target),
                                cellY(target),
                                (distance * 0.5).seconds,
                                Easing.EASE_IN
                            )
                        }
                    }
                    if (movingSprites.isNotEmpty()) playSound(dropSound)

                    val insertedSprites = wave.insertMoves.map { move ->
                        val sprite = addCandy(
                            candySheet,
                            move.tile,
                            cellX(move.target),
                            FIELD_TOP - gridTileSize,
                            candySize
                        )
                        sprite.alpha = 0.0
                        sprites[move.target.row][move.target.column] = sprite
                        Triple(sprite, move.target, move.target.row + 1)
                    }
                    parallel {
                        insertedSprites.forEach { (sprite, target, distance) ->
                            alpha(sprite, 1.0, time = 150.milliseconds, easing = Easing.LINEAR)
                            moveTo(
                                sprite,
                                cellX(target),
                                cellY(target),
                                (distance * 0.5).seconds,
                                Easing.EASE_IN
                            )
                        }
                    }

                    if (wave.multiplier > 1) {
                        val comboPopup = text("x${wave.multiplier}", 68.0, HUD_COLOR, font)
                            .position(625.0, 92.0)
                        parallel {
                            alpha(comboPopup, 0.0, time = 1.5.seconds, easing = Easing.LINEAR)
                        }
                        block { comboPopup.removeFromParent() }
                    }
                }
                block {
                    isAnimating = false
                    if (game.outcome != GameSession.Outcome.InProgress) showFinishOverlay()
                }
            }
        }
    }
    stage.addComponent(dragInput)
    stage.touch {
        start { dragInput.onTouchStart(it) }
        end { dragInput.onTouchEnd(it) }
    }
}

private fun com.soywiz.korge.view.Container.addCandy(
    spriteSheet: com.soywiz.korim.bitmap.Bitmap,
    tile: Tile,
    x: Double,
    y: Double,
    size: Double,
    debugSheet: com.soywiz.korim.bitmap.Bitmap? = null
): Sprite {
    val sheet = debugSheet ?: spriteSheet
    val (column, row, cellSize) = if (debugSheet != null) {
        val index = when (tile) {
            Tile.A -> 0
            Tile.B -> 1
            Tile.C -> 2
            Tile.D -> 3
            Tile.E -> 4
            else -> error("Type de bonbon inattendu : $tile")
        }
        Triple(index % 4, index / 4, DEBUG_SHEET_CELL)
    } else {
        val coordinates = when (tile) {
            Tile.A -> 3 to 2
            Tile.B -> 2 to 1
            Tile.C -> 4 to 0
            Tile.D -> 4 to 1
            Tile.E -> 0 to 3
            else -> error("Type de bonbon inattendu : $tile")
        }
        Triple(coordinates.first, coordinates.second, CANDY_SHEET_CELL)
    }
    val animation = SpriteAnimation(
        sheet,
        cellSize,
        cellSize,
        column * cellSize,
        row * cellSize,
        1,
        1
    )
    val candy = Sprite(animation)
    candy.size(size, size)
    candy.position(x, y)
    addChild(candy)
    return candy
}

private val HUD_COLOR = RGBA(255, 139, 82)
