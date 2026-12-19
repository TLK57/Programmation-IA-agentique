package j4k.candycrush

import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onMove
import com.soywiz.korge.input.onUp
import com.soywiz.korge.view.*
import com.soywiz.korau.sound.SoundChannel
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Level
import j4k.candycrush.model.Tile
import kotlinx.coroutines.delay

/** Coordonne le modèle de partie et ses composants de présentation. */
internal class CandyCrushPresentation(
    private val root: Container,
    private val resources: CandyResources
) {
    init {
        root.image(resources.background).size(VIRTUAL_WIDTH.toDouble(), VIRTUAL_HEIGHT.toDouble())
    }

    private val session = GameSession(Level(Level.DEFAULT_FIELD_DATA, Level.DEFAULT_RESERVE_DATA))
    private val gridX = (VIRTUAL_WIDTH - GRID_COLUMNS * CELL_SIZE) / 2.0
    private val grid = root.container { xy(gridX, GRID_TOP.toDouble()) }
    private val hudContainer = root.container()
    private val effectsLayer = root.container()
    private val gridView = CandyGridView(grid, session.level.field, resources.candyImages)
    private var soundEnabled = true
    private var musicEnabled = false
    private var settingsOpen = false
    private var locked = false
    private var turnGeneration = 0
    private var musicGeneration = 0
    private var musicChannel: SoundChannel? = null
    private val playingEffects = mutableListOf<SoundChannel>()
    private var dragStart: Position? = null
    private var dragOriginX = 0.0
    private var dragOriginY = 0.0
    private var shownScore = session.score
    private var shownMoves = session.remainingMoves
    private var shownObjectives = objectivesNow()
    private lateinit var hud: CandyHud
    private val animations = CandyAnimations(
        grid = grid,
        candyViews = gridView.candyViews,
        candyImages = resources.candyImages,
        gridX = gridX,
        currentGeneration = { turnGeneration },
        createText = { text, size -> effectsLayer.text(text, textSize = size, font = resources.font) }
    )

    /** Charge le fond, prépare les vues et installe les interactions. */
    fun start() {
        hud = createHud()
        refresh()
        installGridGestures()
    }

    private fun createHud() = CandyHud(
        root = root,
        view = hudContainer,
        resources = resources,
        onSettingsToggle = { open ->
            settingsOpen = open
            renderHud()
        },
        onSoundToggle = { toggleSound() },
        onMusicToggle = { toggleMusic() },
        onShuffle = { resetBoard(shuffle = true) },
        onRestart = { resetBoard(shuffle = false) }
    )

    private fun refresh() {
        shownScore = session.score
        shownMoves = session.remainingMoves
        shownObjectives = objectivesNow()
        gridView.draw()
        renderHud()
    }

    private fun renderHud() {
        hud.render(
            moves = shownMoves,
            score = shownScore,
            objectives = shownObjectives,
            objectiveTiles = session.level.objectives.map { it.tile },
            settingsOpen = settingsOpen,
            soundEnabled = soundEnabled,
            musicEnabled = musicEnabled
        )
    }

    private fun objectivesNow(): Map<Tile, Int> =
        session.level.objectives.associate { it.tile to session.remainingFor(it.tile) }

    private fun toggleSound() {
        soundEnabled = !soundEnabled
        if (!soundEnabled) stopPlayingEffects()
        renderHud()
    }

    private suspend fun toggleMusic() {
        musicEnabled = !musicEnabled
        val generation = ++musicGeneration
        if (!musicEnabled) {
            musicChannel?.stop()
            musicChannel = null
        }
        renderHud()
        if (!musicEnabled) return
        playMusicPlaylist(generation)
    }

    private suspend fun playMusicPlaylist(generation: Int) {
        var trackIndex = 0
        while (musicEnabled && generation == musicGeneration) {
            val channel = resources.playMusicTrack(trackIndex)
            musicChannel = channel
            while (musicEnabled && generation == musicGeneration && channel.current < channel.total) {
                delay(MUSIC_POLL_MILLIS)
            }
            if (musicEnabled && generation == musicGeneration) {
                trackIndex = (trackIndex + 1) % resources.musicTrackCount
            }
        }
    }

    private fun resetBoard(shuffle: Boolean) {
        turnGeneration++
        locked = false
        dragStart = null
        stopPlayingEffects()
        effectsLayer.removeChildren()
        if (shuffle) session.shuffle() else session.restart()
        hud.dismissEndScreen()
        refresh()
    }

    private fun stopPlayingEffects() {
        playingEffects.forEach { it.stop() }
        playingEffects.clear()
    }

    private suspend fun playEffect(name: String) {
        if (!soundEnabled) return
        playingEffects.removeAll { it.current >= it.total }
        resources.effects[name]?.play()?.let { playingEffects += it }
    }

    private fun installGridGestures() {
        grid.onDown { event ->
            if (!locked && session.state == GameState.PLAYING) {
                val point = event.currentPosLocal
                dragOriginX = point.x
                dragOriginY = point.y
                dragStart = gridPosition(point.x, point.y).takeIf(::isOnGrid)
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

    private fun isOnGrid(position: Position) =
        position.column in 0 until GRID_COLUMNS && position.row in 0 until GRID_ROWS

    private suspend fun processDrop(end: Position) {
        val start = dragStart
        dragStart = null
        if (locked || session.state != GameState.PLAYING || start == null || !isAdjacent(start, end)) return

        locked = true
        val generation = turnGeneration
        try {
            if (!session.level.field[start].isTile() || !session.level.field[end].isTile()) return
            val mechanics = GameMechanics(session.level.field)
            if (!mechanics.isSwapAllowed(start, end)) {
                animateRejectedSwap(start, end, generation)
                return
            }
            resolveAcceptedSwap(start, end, generation)
        } finally {
            if (turnGeneration == generation) locked = false
        }
    }

    private fun isAdjacent(first: Position, second: Position): Boolean =
        isOnGrid(second) &&
            kotlin.math.abs(first.column - second.column) +
            kotlin.math.abs(first.row - second.row) == 1

    private suspend fun animateRejectedSwap(start: Position, end: Position, generation: Int) {
        animations.swap(start, end, keepSwapped = false, generation = generation)
        if (generation == turnGeneration) playEffect("wrong_move")
    }

    private suspend fun resolveAcceptedSwap(start: Position, end: Position, generation: Int) {
        animations.swap(start, end, keepSwapped = true, generation = generation)
        if (generation != turnGeneration) return
        val result = session.playSwap(start, end)
        shownMoves = result.remainingMoves
        renderHud()
        for ((index, wave) in result.waves.withIndex()) {
            if (!resolveWave(wave, index, generation)) return
        }
        if (generation != turnGeneration) return
        shownScore = result.score
        shownObjectives = objectivesNow()
        renderHud()
        if (session.state != GameState.PLAYING) hud.showEndScreen(session.state)
    }

    private suspend fun resolveWave(wave: WaveResult, index: Int, generation: Int): Boolean {
        animations.removal(wave.removed, generation)
        if (generation != turnGeneration) return false
        shownScore = wave.scoreAfterWave
        shownObjectives = wave.remainingObjectives
        renderHud()
        playEffect(if (index == 0) "clear" else "multi_${wave.multiplier.coerceAtMost(MAX_COMBO_SOUND_LEVEL)}")
        animations.drop(wave.dropMoves, generation)
        if (generation != turnGeneration) return false
        if (wave.dropMoves.isNotEmpty() && soundEnabled) playingEffects += resources.dropSound.play()
        animations.insertion(wave.insertions, generation)
        if (generation != turnGeneration) return false
        animations.waveMessage(wave, generation)
        return generation == turnGeneration
    }

    private companion object {
        const val MUSIC_POLL_MILLIS = 100L
        const val MAX_COMBO_SOUND_LEVEL = 6
    }
}
