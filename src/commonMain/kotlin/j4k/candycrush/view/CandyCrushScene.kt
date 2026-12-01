package j4k.candycrush.view

import com.soywiz.klock.seconds
import com.soywiz.korau.sound.Sound
import com.soywiz.korau.sound.SoundChannel
import com.soywiz.korau.sound.readMusic
import com.soywiz.korau.sound.readSound
import com.soywiz.korev.Key
import com.soywiz.korge.input.keys
import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onMove
import com.soywiz.korge.input.onUp
import com.soywiz.korge.scene.Scene
import com.soywiz.korge.tween.get
import com.soywiz.korge.tween.tween
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.SContainer
import com.soywiz.korge.view.Text
import com.soywiz.korge.view.alpha
import com.soywiz.korge.view.centered
import com.soywiz.korge.view.container
import com.soywiz.korge.view.image
import com.soywiz.korge.view.position
import com.soywiz.korge.view.roundRect
import com.soywiz.korge.view.size
import com.soywiz.korge.view.text
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.BmpSlice
import com.soywiz.korim.bitmap.sliceWithSize
import com.soywiz.korim.color.RGBA
import com.soywiz.korim.font.BitmapFont
import com.soywiz.korim.font.readBitmapFont
import com.soywiz.korim.format.readBitmap
import com.soywiz.korio.async.launchImmediately
import com.soywiz.korio.file.std.resourcesVfs
import j4k.candycrush.GameSession
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Tile
import kotlin.math.abs

/**
 * Scène principale du jeu en résolution virtuelle 810 x 1440 (mode portrait).
 */
class CandyCrushScene : Scene() {

    private val session = GameSession()
    private lateinit var positionGrid: PositionGrid

    private lateinit var candySlices: Map<Tile, BmpSlice>
    private lateinit var debugSlices: Map<Tile, BmpSlice>
    private var debugLettersMode = false

    private lateinit var bigFont: BitmapFont
    private lateinit var smallFont: BitmapFont

    private lateinit var movesText: Text
    private lateinit var objAText: Text
    private lateinit var objCText: Text
    private lateinit var scoreText: Text
    private lateinit var multiplierText: Text

    private lateinit var boardContainer: Container
    private lateinit var floatingLayer: Container
    private lateinit var settingsDrawer: Container
    private lateinit var endModalContainer: Container
    private lateinit var endTitleText: Text

    private val spriteGrid: Array<Array<Image?>> = Array(9) { arrayOfNulls(5) }

    private var isAnimating = false
    private var isSettingsOpen = false
    private var soundEnabled = true
    private var musicEnabled = false
    private var dragStartPos: Position? = null
    private var dragStartPx: Pair<Double, Double>? = null

    private var clearSound: Sound? = null
    private var wrongSound: Sound? = null
    private var comboSounds: Map<Int, Sound> = emptyMap()
    private var musicTracks: List<Sound> = emptyList()
    private var musicChannel: SoundChannel? = null
    private var currentMusicIndex = 0

    private lateinit var soundBtnImage: Image
    private lateinit var musicBtnImage: Image
    private lateinit var soundOnBmp: Bitmap
    private lateinit var soundOffBmp: Bitmap
    private lateinit var musicOnBmp: Bitmap
    private lateinit var musicOffBmp: Bitmap

    override suspend fun SContainer.sceneMain() {
        val bgBitmap = resourcesVfs["images/background.png"].readBitmap()
        val donutsSheet = resourcesVfs["images/candy_donuts.png"].readBitmap()
        val debugSheet = resourcesVfs["images/test_fruits.png"].readBitmap()
        val arrowsBmp = resourcesVfs["images/text_arrows_move.png"].readBitmap()

        val settingsBmp = resourcesVfs["images/gui_settings.png"].readBitmap()
        soundOnBmp = resourcesVfs["images/gui_sound_on.png"].readBitmap()
        soundOffBmp = resourcesVfs["images/gui_sound_off.png"].readBitmap()
        musicOnBmp = resourcesVfs["images/gui_music_on.png"].readBitmap()
        musicOffBmp = resourcesVfs["images/gui_music_off.png"].readBitmap()
        val shuffleBmp = resourcesVfs["images/gui_shuffle.png"].readBitmap()
        val restartBmp = resourcesVfs["images/gui_restart.png"].readBitmap()
        val modalBoxBmp = resourcesVfs["images/message_box.9.png"].readBitmap()
        val buttonBmp = resourcesVfs["images/button.png"].readBitmap()

        bigFont = resourcesVfs["fonts/candy.fnt"].readBitmapFont()
        smallFont = resourcesVfs["fonts/candy-small.fnt"].readBitmapFont()

        loadAudioAssets()

        candySlices = mapOf(
            Tile.A to sliceSheet(donutsSheet, index1Based = 14, cols = 5, tilePx = 212),
            Tile.B to sliceSheet(donutsSheet, index1Based = 8, cols = 5, tilePx = 212),
            Tile.C to sliceSheet(donutsSheet, index1Based = 5, cols = 5, tilePx = 212),
            Tile.D to sliceSheet(donutsSheet, index1Based = 10, cols = 5, tilePx = 212),
            Tile.E to sliceSheet(donutsSheet, index1Based = 16, cols = 5, tilePx = 212)
        )

        debugSlices = mapOf(
            Tile.A to sliceSheet(debugSheet, index1Based = 1, cols = 4, tilePx = 212),
            Tile.B to sliceSheet(debugSheet, index1Based = 2, cols = 4, tilePx = 212),
            Tile.C to sliceSheet(debugSheet, index1Based = 3, cols = 4, tilePx = 212),
            Tile.D to sliceSheet(debugSheet, index1Based = 4, cols = 4, tilePx = 212),
            Tile.E to sliceSheet(debugSheet, index1Based = 5, cols = 4, tilePx = 212)
        )

        image(bgBitmap) {
            size(VIRTUAL_WIDTH, VIRTUAL_HEIGHT)
        }

        val cols = session.field.columnsSize
        val rows = session.field.rowSize
        val maxBoardHeight = VIRTUAL_HEIGHT - GRID_TOP_Y - 70
        val maxBoardWidth = VIRTUAL_WIDTH - 140
        val tileSize = minOf(maxBoardWidth / cols, maxBoardHeight / rows)
        val boardWidth = cols * tileSize
        val boardHeight = rows * tileSize
        val gridX = (VIRTUAL_WIDTH - boardWidth) / 2
        val gridY = GRID_TOP_Y

        positionGrid = PositionGrid(
            x = gridX,
            y = gridY,
            columns = cols,
            rows = rows,
            tileSize = tileSize
        )

        roundRect(
            width = boardWidth + 44.0,
            height = boardHeight + 44.0,
            rx = 36.0,
            fill = RGBA(255, 255, 255, 190)
        ) {
            position(gridX - 22.0, gridY - 22.0)
        }

        image(arrowsBmp) {
            size(64.0, 52.0)
            position(112.0, 74.0)
        }
        movesText = text("${session.remainingMoves}", textSize = 44.0, font = smallFont) {
            position(114.0, 132.0)
        }

        image(candySlices.getValue(Tile.A)) {
            size(58.0, 58.0)
            position(222.0, 70.0)
        }
        objAText = text("${session.getRemainingObjective(Tile.A)}", textSize = 44.0, font = smallFont) {
            position(224.0, 132.0)
        }

        image(candySlices.getValue(Tile.C)) {
            size(58.0, 58.0)
            position(322.0, 70.0)
        }
        objCText = text("${session.getRemainingObjective(Tile.C)}", textSize = 44.0, font = smallFont) {
            position(324.0, 132.0)
        }

        scoreText = text("0", textSize = 62.0, font = bigFont) {
            position(660.0, 68.0)
        }
        multiplierText = text("", textSize = 58.0, font = bigFont) {
            position(530.0, 148.0)
            alpha = 0.0
        }

        boardContainer = container()
        floatingLayer = container()
        rebuildAllSprites()

        val settingsBtn = image(settingsBmp) {
            size(82.0, 82.0)
            position(VIRTUAL_WIDTH - 98.0, 16.0)
        }
        settingsDrawer = container {
            position(VIRTUAL_WIDTH - 98.0, 108.0)
            visible = false
        }

        soundBtnImage = settingsDrawer.image(soundOnBmp) {
            size(82.0, 82.0)
            position(0.0, 0.0)
            onClick {
                soundEnabled = !soundEnabled
                bitmap = if (soundEnabled) soundOnBmp.slice() else soundOffBmp.slice()
            }
        }

        musicBtnImage = settingsDrawer.image(musicOffBmp) {
            size(82.0, 82.0)
            position(0.0, 92.0)
            onClick {
                musicEnabled = !musicEnabled
                bitmap = if (musicEnabled) musicOnBmp.slice() else musicOffBmp.slice()
                updateMusicPlayback()
            }
        }

        settingsDrawer.image(shuffleBmp) {
            size(82.0, 82.0)
            position(0.0, 184.0)
            onClick {
                if (!isAnimating) {
                    session.shuffleNewGrid()
                    syncAfterReset()
                }
            }
        }

        settingsDrawer.image(restartBmp) {
            size(82.0, 82.0)
            position(0.0, 276.0)
            onClick {
                if (!isAnimating) {
                    session.restartLevel()
                    syncAfterReset()
                }
            }
        }

        settingsBtn.onClick {
            isSettingsOpen = !isSettingsOpen
            settingsDrawer.visible = isSettingsOpen
        }

        endModalContainer = container {
            visible = false
            position(VIRTUAL_WIDTH / 2.0 - 220.0, VIRTUAL_HEIGHT / 2.0 - 190.0)

            image(modalBoxBmp) {
                size(440.0, 380.0)
            }

            endTitleText = text("Bravo !", textSize = 58.0, font = bigFont) {
                position(105.0, 44.0)
            }

            container {
                position(70.0, 150.0)
                image(buttonBmp) { size(300.0, 84.0) }
                text("Rejouer", textSize = 38.0, font = smallFont) {
                    position(75.0, 22.0)
                }
                onClick {
                    session.restartLevel()
                    syncAfterReset()
                }
            }

            container {
                position(70.0, 250.0)
                image(buttonBmp) { size(300.0, 84.0) }
                text("Nouvelle grille", textSize = 30.0, font = smallFont) {
                    position(38.0, 26.0)
                }
                onClick {
                    session.shuffleNewGrid()
                    syncAfterReset()
                }
            }
        }

        onDown { info ->
            if (isAnimating || endModalContainer.visible) return@onDown
            val px = info.currentPosStage.x.toInt()
            val py = info.currentPosStage.y.toInt()
            val pos = positionGrid.getField(px, py)
            if (positionGrid.isOnGrid(pos) && session.field[pos].isTile()) {
                dragStartPos = pos
                dragStartPx = info.currentPosStage.x to info.currentPosStage.y
            }
        }

        onMove { info ->
            val startPos = dragStartPos ?: return@onMove
            val startPx = dragStartPx ?: return@onMove
            if (isAnimating || endModalContainer.visible) return@onMove

            val dx = info.currentPosStage.x - startPx.first
            val dy = info.currentPosStage.y - startPx.second
            if (abs(dx) >= positionGrid.tileSize || abs(dy) >= positionGrid.tileSize) {
                val target = resolveAdjacentTarget(startPos, dx, dy)
                dragStartPos = null
                dragStartPx = null
                if (target != null) {
                    launchImmediately { handleSwapGesture(startPos, target) }
                }
            }
        }

        onUp { info ->
            val startPos = dragStartPos ?: return@onUp
            val startPx = dragStartPx ?: return@onUp
            dragStartPos = null
            dragStartPx = null
            if (isAnimating || endModalContainer.visible) return@onUp

            val dx = info.currentPosStage.x - startPx.first
            val dy = info.currentPosStage.y - startPx.second
            if (abs(dx) > 12.0 || abs(dy) > 12.0) {
                val target = resolveAdjacentTarget(startPos, dx, dy)
                if (target != null) {
                    launchImmediately { handleSwapGesture(startPos, target) }
                }
            }
        }

        keys {
            down(Key.P) {
                println("=== Grille courante ===")
                println(session.field.toString())
            }
            down(Key.D) {
                debugLettersMode = !debugLettersMode
                rebuildAllSprites()
            }
            down(Key.S) {
                if (!isAnimating) {
                    session.shuffleNewGrid()
                    syncAfterReset()
                }
            }
            down(Key.R) {
                if (!isAnimating) {
                    session.restartLevel()
                    syncAfterReset()
                }
            }
        }
    }

    private fun resolveAdjacentTarget(start: Position, dx: Double, dy: Double): Position? {
        val target = if (abs(dx) >= abs(dy)) {
            Position(start.column + if (dx > 0) 1 else -1, start.row)
        } else {
            Position(start.column, start.row + if (dy > 0) 1 else -1)
        }
        return target.takeIf { positionGrid.isOnGrid(it) }
    }

    private suspend fun handleSwapGesture(a: Position, b: Position) {
        if (isAnimating) return
        isAnimating = true
        try {
            when (val outcome = session.performSwap(a, b)) {
                is GameSession.SwapOutcome.Ignored -> Unit

                is GameSession.SwapOutcome.Invalid -> {
                    playSfx(wrongSound)
                    animateInvalidSwap(a, b)
                }

                is GameSession.SwapOutcome.Valid -> {
                    updateHudCounters()
                    animateSwap(a, b)
                    for (wave in outcome.waves) {
                        if (wave.waveNumber == 1) {
                            playSfx(clearSound)
                        } else {
                            val comboKey = wave.multiplier.coerceIn(2, 6)
                            playSfx(comboSounds[comboKey])
                            showMultiplierBanner(wave.multiplier)
                        }
                        animateWave(wave)
                        updateHudCounters()
                    }
                    if (outcome.statusAfter == GameSession.Status.WON) {
                        endTitleText.text = "Bravo !"
                        endModalContainer.visible = true
                    } else if (outcome.statusAfter == GameSession.Status.LOST) {
                        endTitleText.text = "Perdu !"
                        endModalContainer.visible = true
                    }
                }
            }
        } finally {
            isAnimating = false
        }
    }

    private suspend fun animateInvalidSwap(a: Position, b: Position) {
        val spriteA = spriteGrid[a.row][a.column] ?: return
        val spriteB = spriteGrid[b.row][b.column] ?: return
        val posA = cellCenterCoords(a)
        val posB = cellCenterCoords(b)

        spriteA.tween(spriteA::x[posB.first], spriteA::y[posB.second], time = 0.14.seconds)
        spriteB.tween(spriteB::x[posA.first], spriteB::y[posA.second], time = 0.14.seconds)
        spriteA.tween(spriteA::x[posA.first], spriteA::y[posA.second], time = 0.14.seconds)
        spriteB.tween(spriteB::x[posB.first], spriteB::y[posB.second], time = 0.14.seconds)
    }

    private suspend fun animateSwap(a: Position, b: Position) {
        val spriteA = spriteGrid[a.row][a.column]
        val spriteB = spriteGrid[b.row][b.column]
        val posA = cellCenterCoords(a)
        val posB = cellCenterCoords(b)

        spriteA?.tween(spriteA::x[posB.first], spriteA::y[posB.second], time = 0.18.seconds)
        spriteB?.tween(spriteB::x[posA.first], spriteB::y[posA.second], time = 0.18.seconds)

        spriteGrid[a.row][a.column] = spriteB
        spriteGrid[b.row][b.column] = spriteA
    }

    private suspend fun animateWave(wave: GameSession.WaveResult) {
        if (wave.removedCells.isNotEmpty()) {
            val midCell = wave.removedCells[wave.removedCells.size / 2]
            val midCoords = cellCenterCoords(midCell.position)
            spawnFloatingPoints(wave.pointsEarned, midCoords.first, midCoords.second)
        }

        for (cell in wave.removedCells) {
            val sp = spriteGrid[cell.position.row][cell.position.column]
            sp?.tween(sp::alpha[0.0], sp::scaleX[0.2], sp::scaleY[0.2], time = 0.2.seconds)
            sp?.removeFromParent()
            spriteGrid[cell.position.row][cell.position.column] = null
        }

        for (drop in wave.dropMoves) {
            val sp = spriteGrid[drop.tile.row][drop.tile.column]
            spriteGrid[drop.tile.row][drop.tile.column] = null
            spriteGrid[drop.target.row][drop.target.column] = sp
            val dest = cellCenterCoords(drop.target)
            val rowsMoved = (drop.target.row - drop.tile.row).coerceAtLeast(1)
            sp?.tween(sp::y[dest.second], time = (0.08 * rowsMoved).seconds)
        }

        for (ins in wave.insertMoves) {
            val dest = cellCenterCoords(ins.target)
            val sp = createCandySprite(ins.tile, dest.first, positionGrid.y - positionGrid.tileSize * 0.5)
            sp.alpha = 0.0
            spriteGrid[ins.target.row][ins.target.column] = sp
            sp.tween(sp::alpha[1.0], sp::y[dest.second], time = 0.22.seconds)
        }
    }

    private fun spawnFloatingPoints(points: Int, x: Double, y: Double) {
        val label = floatingLayer.text("+$points", textSize = 46.0, font = bigFont) {
            position(x - 45.0, y - 20.0)
        }
        launchImmediately {
            label.tween(label::y[y - 80.0], label::alpha[0.0], time = 1.0.seconds)
            label.removeFromParent()
        }
    }

    private fun showMultiplierBanner(multiplier: Int) {
        multiplierText.text = "x$multiplier"
        multiplierText.alpha = 1.0
        launchImmediately {
            multiplierText.tween(multiplierText::alpha[0.0], time = 1.5.seconds)
        }
    }

    private fun rebuildAllSprites() {
        boardContainer.removeChildren()
        for (r in 0 until session.field.rowSize) {
            for (c in 0 until session.field.columnsSize) {
                val tile = session.field[c, r]
                if (tile.isTile()) {
                    val coords = cellCenterCoords(Position(c, r))
                    spriteGrid[r][c] = createCandySprite(tile, coords.first, coords.second)
                } else {
                    spriteGrid[r][c] = null
                }
            }
        }
    }

    private fun createCandySprite(tile: Tile, centerX: Double, centerY: Double): Image {
        val slice = if (debugLettersMode) debugSlices.getValue(tile) else candySlices.getValue(tile)
        val candySize = positionGrid.tileSize * 0.85
        return boardContainer.image(slice) {
            centered
            size(candySize, candySize)
            position(centerX, centerY)
        }
    }

    private fun cellCenterCoords(pos: Position): Pair<Double, Double> {
        val topLeft = positionGrid.getPosition(pos)
        val half = positionGrid.tileSize / 2.0
        return (topLeft.x + half) to (topLeft.y + half)
    }

    private fun updateHudCounters() {
        movesText.text = "${session.remainingMoves}"
        objAText.text = "${session.getRemainingObjective(Tile.A)}"
        objCText.text = "${session.getRemainingObjective(Tile.C)}"
        scoreText.text = "${session.score}"
    }

    private fun syncAfterReset() {
        endModalContainer.visible = false
        multiplierText.alpha = 0.0
        updateHudCounters()
        rebuildAllSprites()
    }

    private fun sliceSheet(bitmap: Bitmap, index1Based: Int, cols: Int, tilePx: Int): BmpSlice {
        val idx0 = index1Based - 1
        val col = idx0 % cols
        val row = idx0 / cols
        return bitmap.sliceWithSize(col * tilePx, row * tilePx, tilePx, tilePx)
    }

    private suspend fun loadAudioAssets() {
        clearSound = runCatching { resourcesVfs["sounds/clear.mp3"].readSound() }.getOrNull()
        wrongSound = runCatching { resourcesVfs["sounds/wrong_move.mp3"].readSound() }.getOrNull()
        comboSounds = (2..6).mapNotNull { lvl ->
            runCatching { lvl to resourcesVfs["sounds/multi_$lvl.mp3"].readSound() }.getOrNull()
        }.toMap()
        musicTracks = listOfNotNull(
            runCatching { resourcesVfs["music/monkey_drama.mp3"].readMusic() }.getOrNull(),
            runCatching { resourcesVfs["music/monkey_island_puzzler.mp3"].readMusic() }.getOrNull()
        )
    }

    private fun playSfx(sound: Sound?) {
        if (!soundEnabled || sound == null) return
        launchImmediately { sound.play() }
    }

    private fun updateMusicPlayback() {
        musicChannel?.stop()
        musicChannel = null
        if (musicEnabled && musicTracks.isNotEmpty()) {
            val track = musicTracks[currentMusicIndex % musicTracks.size]
            currentMusicIndex++
            launchImmediately {
                musicChannel = track.playForever()
            }
        }
    }

    companion object {
        const val VIRTUAL_WIDTH = 810
        const val VIRTUAL_HEIGHT = 1440
        const val GRID_TOP_Y = 250
    }
}
