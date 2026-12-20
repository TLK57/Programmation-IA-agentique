package j4k.candycrush.view

import com.soywiz.klock.seconds
import com.soywiz.korge.input.keys
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onMove
import com.soywiz.korge.input.onUpAnywhere
import com.soywiz.korge.scene.Scene
import com.soywiz.korge.tween.get
import com.soywiz.korge.tween.tween
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.SContainer
import com.soywiz.korge.view.SolidRect
import com.soywiz.korge.view.Text
import com.soywiz.korge.view.View
import com.soywiz.korge.view.anchor
import com.soywiz.korge.view.clipContainer
import com.soywiz.korge.view.container
import com.soywiz.korge.view.image
import com.soywiz.korge.view.position
import com.soywiz.korge.view.roundRect
import com.soywiz.korge.view.size
import com.soywiz.korge.view.solidRect
import com.soywiz.korge.view.text
import com.soywiz.korev.Key
import com.soywiz.korim.bitmap.slice
import com.soywiz.korim.color.Colors
import com.soywiz.korim.color.RGBA
import com.soywiz.korim.text.TextAlignment
import com.soywiz.korio.async.launchImmediately
import com.soywiz.korma.geom.Point
import com.soywiz.korma.interpolation.Easing
import j4k.candycrush.GameEngine
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Tile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Scène principale du jeu Candy Crush gérant l'affichage, les animations,
 * les entrées souris/tactiles, l'audio et les menus.
 */
class CandyScene : Scene() {

    private val engine = GameEngine()
    private lateinit var boardLayout: BoardLayout
    private lateinit var positionGrid: PositionGrid

    private lateinit var assets: CandyResources
    private lateinit var audio: AudioController
    private lateinit var sceneScope: CoroutineScope
    private lateinit var boardHost: Container
    private lateinit var boardLayer: Container
    private lateinit var effectsLayer: Container
    private lateinit var objectivesContainer: Container
    private lateinit var gridHitArea: SolidRect
    private lateinit var settingsMenu: SettingsMenuView
    private lateinit var endGameDialog: EndGameDialogView

    private lateinit var movesText: Text
    private lateinit var scoreText: Text
    private lateinit var multiplierText: Text
    private val objectiveIcons = mutableMapOf<Tile, Image>()
    private val objectiveTexts = mutableMapOf<Tile, Text>()

    private var tileViews: Array<Array<Image?>> = emptyArray()

    private var isAnimating: Boolean = false
    private var isDragging: Boolean = false
    private var dragStartCell: Position? = null
    private var dragStartX: Double = 0.0
    private var dragStartY: Double = 0.0
    private var debugLetterMode: Boolean = false

    private var activeAnimationJob: Job? = null
    private var multiplierPopupJob: Job? = null

    override suspend fun SContainer.sceneMain() {
        assets = CandyResources.load()
        sceneScope = CoroutineScope(this@CandyScene.coroutineContext)
        audio = AudioController(assets, sceneScope)

        image(assets.background.slice()) {
            scaledWidth = VIRTUAL_WIDTH
            scaledHeight = VIRTUAL_HEIGHT
        }

        boardHost = container()
        effectsLayer = container()

        buildHud(this)

        // Zone de capture des appuis sur la grille (redimensionnée selon le niveau courant)
        gridHitArea = solidRect(
            width = 1.0,
            height = 1.0,
            color = Colors.TRANSPARENT_BLACK
        )

        settingsMenu = SettingsMenuView(
            resources = assets,
            audio = audio,
            onShuffle = { performShuffle() },
            onRestart = { performRestart() }
        )
        addChild(settingsMenu)

        endGameDialog = EndGameDialogView(
            resources = assets,
            virtualWidth = VIRTUAL_WIDTH,
            virtualHeight = VIRTUAL_HEIGHT,
            onReplay = { performRestart() },
            onNewGrid = { performShuffle() },
            onNextLevel = { performNextLevel() }
        )
        addChild(endGameDialog)

        configureLevelViews()

        wireGridGestures(this, gridHitArea)
        wireDebugKeys(this)
    }

    private fun buildHud(root: SContainer) {
        root.image(assets.movesIcon.slice()) {
            anchor(0.5, 0.5)
            scaledWidth = HUD_ICON_SIZE
            scaledHeight = HUD_ICON_SIZE
            position(MOVES_HUD_X, HUD_ICON_Y)
        }

        movesText = root.text(
            text = engine.movesLeft.toString(),
            textSize = HUD_COUNTER_SIZE,
            font = assets.smallFont,
            alignment = TextAlignment.MIDDLE_CENTER
        ) {
            position(MOVES_HUD_X, HUD_COUNTER_Y)
        }

        objectivesContainer = root.container()

        scoreText = root.text(
            text = "0",
            textSize = SCORE_TEXT_SIZE,
            font = assets.largeFont,
            alignment = TextAlignment.MIDDLE_CENTER
        ) {
            position(SCORE_X, SCORE_Y)
        }

        multiplierText = root.text(
            text = "",
            textSize = MULTIPLIER_TEXT_SIZE,
            font = assets.largeFont,
            alignment = TextAlignment.MIDDLE_CENTER
        ) {
            position(SCORE_X, MULTIPLIER_Y)
            alpha = 0.0
            visible = false
        }
    }

    private fun rebuildObjectiveHud() {
        objectivesContainer.removeChildren()
        objectiveIcons.clear()
        objectiveTexts.clear()

        engine.objectives.forEachIndexed { index, objective ->
            val iconX = OBJECTIVES_START_X + index * OBJECTIVES_SPACING_X
            val sprite = assets.spriteFor(objective.tile, debugLetterMode)
            if (sprite != null) {
                val icon = objectivesContainer.image(sprite) {
                    anchor(0.5, 0.5)
                    scaledWidth = HUD_ICON_SIZE
                    scaledHeight = HUD_ICON_SIZE
                    position(iconX, HUD_ICON_Y)
                }
                objectiveIcons[objective.tile] = icon
            }

            val counterText = objectivesContainer.text(
                text = engine.remainingObjective(objective.tile).toString(),
                textSize = HUD_COUNTER_SIZE,
                font = assets.smallFont,
                alignment = TextAlignment.MIDDLE_CENTER
            ) {
                position(iconX, HUD_COUNTER_Y)
            }
            objectiveTexts[objective.tile] = counterText
        }
    }

    private fun configureLevelViews() {
        val columns = engine.field.columnsSize
        val rows = engine.field.rowSize
        boardLayout = BoardLayout.forGrid(columns, rows)
        positionGrid = boardLayout.toPositionGrid()
        tileViews = Array(rows) { arrayOfNulls<Image>(columns) }

        boardHost.removeChildren()
        // Panneau blanc translucide derrière la grille (Figure 1 / Figure 5)
        boardHost.roundRect(
            width = boardLayout.panelWidth,
            height = boardLayout.panelHeight,
            rx = boardLayout.panelCornerRadius,
            fill = RGBA(255, 255, 255, 200)
        ) {
            position(boardLayout.panelX, boardLayout.panelY)
        }

        val clipArea = boardHost.clipContainer(boardLayout.panelWidth, boardLayout.panelHeight) {
            position(boardLayout.panelX, boardLayout.panelY)
        }
        boardLayer = clipArea.container {
            position(-boardLayout.panelX, -boardLayout.panelY)
        }

        gridHitArea.size(boardLayout.gridWidth.toDouble(), boardLayout.gridHeight.toDouble())
        gridHitArea.position(boardLayout.gridX.toDouble(), boardLayout.gridY.toDouble())

        rebuildObjectiveHud()
        rebuildBoardViews()
        refreshHud()
    }

    private fun wireGridGestures(root: SContainer, gridHitArea: View) {
        gridHitArea.onDown {
            if (isAnimating || endGameDialog.visible) return@onDown
            val pos = root.localMouseXY(views)
            val cell = positionGrid.getField(pos.x.toInt(), pos.y.toInt())
            if (!positionGrid.isOnGrid(cell)) return@onDown
            if (engine.field[cell].isNotTile()) return@onDown

            isDragging = true
            dragStartCell = cell
            dragStartX = pos.x
            dragStartY = pos.y
        }

        root.onMove {
            if (!isDragging || isAnimating || endGameDialog.visible) return@onMove
            val startCell = dragStartCell ?: return@onMove
            val pos = root.localMouseXY(views)
            val distance = hypot(pos.x - dragStartX, pos.y - dragStartY)
            if (distance >= positionGrid.tileSize) {
                val endCell = positionGrid.getField(pos.x.toInt(), pos.y.toInt())
                cancelDrag()
                handleSwapAttempt(startCell, endCell)
            }
        }

        root.onUpAnywhere {
            if (!isDragging) return@onUpAnywhere
            val startCell = dragStartCell
            cancelDrag()
            if (startCell == null || isAnimating || endGameDialog.visible) return@onUpAnywhere

            val pos = root.localMouseXY(views)
            val endCell = positionGrid.getField(pos.x.toInt(), pos.y.toInt())
            if (endCell != startCell) {
                handleSwapAttempt(startCell, endCell)
            }
        }
    }

    private fun wireDebugKeys(root: SContainer) {
        root.keys {
            down(Key.P) {
                println(engine.field.toString())
            }
            down(Key.D) {
                debugLetterMode = !debugLetterMode
                refreshAllSprites()
            }
            down(Key.S) {
                if (!isAnimating) {
                    performShuffle()
                }
            }
            down(Key.R) {
                performRestart()
            }
        }
    }

    private fun cancelDrag() {
        isDragging = false
        dragStartCell = null
    }

    private fun handleSwapAttempt(a: Position, b: Position) {
        if (!positionGrid.isOnGrid(a) || !positionGrid.isOnGrid(b)) return
        if (abs(a.column - b.column) + abs(a.row - b.row) != 1) return
        if (engine.field[a].isNotTile() || engine.field[b].isNotTile()) return

        settingsMenu.closeMenu()
        isAnimating = true
        activeAnimationJob = sceneScope.launchImmediately {
            try {
                executeSwapAndResolve(a, b)
            } catch (_: CancellationException) {
                // Annulation normale lors d'un recommencer / mélanger
            } finally {
                isAnimating = false
                activeAnimationJob = null
            }
        }
    }

    private suspend fun executeSwapAndResolve(a: Position, b: Position) {
        val viewA = tileViews[a.row][a.column] ?: return
        val viewB = tileViews[b.row][b.column] ?: return
        val posA = cellCenter(a.column, a.row)
        val posB = cellCenter(b.column, b.row)

        if (!engine.isSwapAllowed(a, b)) {
            audio.playWrongMove()
            animateSwap(viewA, posA, posB, viewB, posB, posA)
            animateSwap(viewA, posB, posA, viewB, posA, posB)
            return
        }

        // Échange valide : animation puis résolution des vagues
        animateSwap(viewA, posA, posB, viewB, posB, posA)
        tileViews[a.row][a.column] = viewB
        tileViews[b.row][b.column] = viewA

        var wave = engine.beginMove(a, b)
        refreshHud()

        while (wave != null) {
            animateWave(wave)
            wave = engine.resolveNextChainWave()
            refreshHud()
        }

        if (engine.status != GameEngine.GameStatus.PLAYING) {
            endGameDialog.show(
                won = engine.status == GameEngine.GameStatus.WON,
                showNextLevel = engine.canAdvanceToNextLevel()
            )
        }
    }

    private suspend fun animateSwap(
        viewA: Image,
        fromA: Point,
        toA: Point,
        viewB: Image,
        fromB: Point,
        toB: Point
    ) {
        coroutineScope {
            val jobA = launch {
                viewA.tween(
                    viewA::x[fromA.x, toA.x],
                    viewA::y[fromA.y, toA.y],
                    time = SWAP_DURATION,
                    easing = Easing.EASE_IN_OUT
                )
            }
            val jobB = launch {
                viewB.tween(
                    viewB::x[fromB.x, toB.x],
                    viewB::y[fromB.y, toB.y],
                    time = SWAP_DURATION,
                    easing = Easing.EASE_IN_OUT
                )
            }
            joinAll(jobA, jobB)
        }
    }

    private suspend fun animateWave(wave: GameEngine.WaveResult) {
        if (wave.waveNumber == 1) {
            audio.playClear()
        } else {
            audio.playCombo(wave.multiplier)
        }

        refreshHud()
        launchPointsPopup(wave.popupPosition, wave.pointsEarned)
        if (wave.multiplier > 1) {
            showMultiplierBanner(wave.multiplier)
        }

        // 1. Suppression animée en parallèle (~0,2 s)
        val removedViews = wave.removedCells.mapNotNull { cell ->
            val view = tileViews[cell.position.row][cell.position.column]
            tileViews[cell.position.row][cell.position.column] = null
            view
        }

        coroutineScope {
            removedViews.map { view ->
                launch {
                    view.tween(
                        view::scaleX[1.0, 0.0],
                        view::scaleY[1.0, 0.0],
                        view::alpha[1.0, 0.0],
                        time = REMOVE_DURATION,
                        easing = Easing.EASE_IN
                    )
                    view.removeFromParent()
                }
            }.joinAll()
        }

        // 2. Chute des bonbons existants et arrivée par le haut en parallèle
        val dropsToAnimate = wave.drops.mapNotNull { move ->
            val view = tileViews[move.tile.row][move.tile.column]
            tileViews[move.tile.row][move.tile.column] = null
            tileViews[move.target.row][move.target.column] = view
            view?.let { move to it }
        }

        val holesCountByColumn = wave.insertions.groupingBy { it.target.column }.eachCount()
        val insertsToAnimate = wave.insertions.map { insertMove ->
            val holesInCol = holesCountByColumn[insertMove.target.column] ?: 1
            val spawnRow = insertMove.target.row - holesInCol
            val spawnPoint = cellCenter(insertMove.target.column, spawnRow)
            val targetPoint = cellCenter(insertMove.target.column, insertMove.target.row)
            val sprite = assets.spriteFor(insertMove.tile, debugLetterMode)
            val newView = boardLayer.image(sprite ?: assets.movesIcon.slice()) {
                anchor(0.5, 0.5)
                scaledWidth = boardLayout.candyDisplaySize
                scaledHeight = boardLayout.candyDisplaySize
                position(spawnPoint.x, spawnPoint.y)
                alpha = 0.0
            }
            tileViews[insertMove.target.row][insertMove.target.column] = newView
            Triple(newView, targetPoint, holesInCol)
        }

        coroutineScope {
            val dropJobs = dropsToAnimate.map { (move, view) ->
                val targetPoint = cellCenter(move.target.column, move.target.row)
                val rowsTravelled = (move.target.row - move.tile.row).coerceAtLeast(1)
                val duration = (rowsTravelled * DROP_SECONDS_PER_ROW).seconds
                launch {
                    view.tween(
                        view::y[view.y, targetPoint.y],
                        time = duration,
                        easing = Easing.EASE_IN
                    )
                }
            }

            val insertJobs = insertsToAnimate.map { (view, targetPoint, rowsTravelled) ->
                val duration = (rowsTravelled.coerceAtLeast(1) * DROP_SECONDS_PER_ROW).seconds
                launch {
                    val fadeJob = launch {
                        view.tween(
                            view::alpha[0.0, 1.0],
                            time = minOf(INSERT_FADE_DURATION, duration),
                            easing = Easing.LINEAR
                        )
                    }
                    val fallJob = launch {
                        view.tween(
                            view::y[view.y, targetPoint.y],
                            time = duration,
                            easing = Easing.EASE_IN
                        )
                    }
                    joinAll(fadeJob, fallJob)
                }
            }

            (dropJobs + insertJobs).joinAll()
        }
    }

    private fun launchPointsPopup(cellPos: Position, points: Int) {
        val center = cellCenter(cellPos.column, cellPos.row)
        val popup = effectsLayer.text(
            text = "+$points",
            textSize = POPUP_POINTS_TEXT_SIZE,
            font = assets.largeFont,
            alignment = TextAlignment.MIDDLE_CENTER
        ) {
            position(center.x, center.y)
        }

        sceneScope.launchImmediately {
            try {
                popup.tween(
                    popup::y[center.y, center.y - POPUP_RISE_DISTANCE],
                    popup::alpha[1.0, 0.0],
                    time = POPUP_DURATION,
                    easing = Easing.EASE_OUT
                )
            } finally {
                popup.removeFromParent()
            }
        }
    }

    private fun showMultiplierBanner(multiplier: Int) {
        multiplierPopupJob?.cancel()
        multiplierText.text = "x$multiplier"
        multiplierText.alpha = 1.0
        multiplierText.visible = true

        multiplierPopupJob = sceneScope.launchImmediately {
            try {
                delay(MULTIPLIER_HOLD_DURATION_MS)
                multiplierText.tween(
                    multiplierText::alpha[1.0, 0.0],
                    time = MULTIPLIER_FADE_DURATION,
                    easing = Easing.EASE_OUT
                )
                multiplierText.visible = false
            } catch (_: CancellationException) {
                // Remplacé par un nouveau multiplicateur ou réinitialisé
            }
        }
    }

    private fun performNextLevel() {
        cancelPendingAnimationsAndPopups()
        if (!engine.loadNextLevel()) return
        endGameDialog.hide()
        configureLevelViews()
    }

    private fun performRestart() {
        cancelPendingAnimationsAndPopups()
        engine.restart()
        endGameDialog.hide()
        rebuildBoardViews()
        refreshHud()
    }

    private fun performShuffle() {
        cancelPendingAnimationsAndPopups()
        engine.shuffle()
        endGameDialog.hide()
        rebuildBoardViews()
        refreshHud()
    }

    private fun cancelPendingAnimationsAndPopups() {
        activeAnimationJob?.cancel()
        activeAnimationJob = null
        multiplierPopupJob?.cancel()
        multiplierPopupJob = null
        isAnimating = false
        cancelDrag()
        multiplierText.visible = false
        multiplierText.alpha = 0.0
        effectsLayer.removeChildren()
    }

    private fun rebuildBoardViews() {
        boardLayer.removeChildren()
        for (row in 0 until engine.field.rowSize) {
            for (column in 0 until engine.field.columnsSize) {
                val tile = engine.field[column, row]
                if (tile.isTile()) {
                    val center = cellCenter(column, row)
                    val sprite = assets.spriteFor(tile, debugLetterMode)
                    val view = boardLayer.image(sprite ?: assets.movesIcon.slice()) {
                        anchor(0.5, 0.5)
                        scaledWidth = boardLayout.candyDisplaySize
                        scaledHeight = boardLayout.candyDisplaySize
                        position(center.x, center.y)
                    }
                    tileViews[row][column] = view
                } else {
                    tileViews[row][column] = null
                }
            }
        }
    }

    private fun refreshAllSprites() {
        for (row in 0 until engine.field.rowSize) {
            for (column in 0 until engine.field.columnsSize) {
                val tile = engine.field[column, row]
                val sprite = assets.spriteFor(tile, debugLetterMode)
                if (sprite != null) {
                    tileViews[row][column]?.bitmap = sprite
                }
            }
        }
        for ((tile, icon) in objectiveIcons) {
            val sprite = assets.spriteFor(tile, debugLetterMode)
            if (sprite != null) {
                icon.bitmap = sprite
            }
        }
    }

    private fun refreshHud() {
        movesText.text = engine.movesLeft.toString()
        scoreText.text = engine.score.toString()
        for (objective in engine.objectives) {
            objectiveTexts[objective.tile]?.text = engine.remainingObjective(objective.tile).toString()
        }
    }

    private fun cellCenter(column: Int, row: Int): Point {
        val topLeft = positionGrid.getPosition(column, row)
        return Point(topLeft.x + positionGrid.tileSize / 2.0, topLeft.y + positionGrid.tileSize / 2.0)
    }

    companion object {
        const val VIRTUAL_WIDTH = BoardLayout.VIRTUAL_WIDTH
        const val VIRTUAL_HEIGHT = BoardLayout.VIRTUAL_HEIGHT

        private const val HUD_ICON_SIZE = 62.0
        private const val HUD_ICON_Y = 74.0
        private const val HUD_COUNTER_Y = 142.0
        private const val HUD_COUNTER_SIZE = 44.0
        private const val MOVES_HUD_X = 152.0
        private const val OBJECTIVES_START_X = 262.0
        private const val OBJECTIVES_SPACING_X = 104.0

        private const val SCORE_X = 586.0
        private const val SCORE_Y = 82.0
        private const val SCORE_TEXT_SIZE = 74.0
        private const val MULTIPLIER_Y = 162.0
        private const val MULTIPLIER_TEXT_SIZE = 70.0

        private const val DROP_SECONDS_PER_ROW = 0.30
        private const val POPUP_RISE_DISTANCE = 60.0
        private const val POPUP_POINTS_TEXT_SIZE = 54.0
        private const val MULTIPLIER_HOLD_DURATION_MS = 500L

        private val SWAP_DURATION = 0.16.seconds
        private val REMOVE_DURATION = 0.20.seconds
        private val INSERT_FADE_DURATION = 0.25.seconds
        private val POPUP_DURATION = 1.0.seconds
        private val MULTIPLIER_FADE_DURATION = 1.0.seconds
    }
}
