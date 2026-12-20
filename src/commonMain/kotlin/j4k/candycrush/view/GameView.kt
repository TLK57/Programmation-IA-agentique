package j4k.candycrush.view

import com.soywiz.klock.seconds
import com.soywiz.korev.Key
import com.soywiz.korge.input.keys
import com.soywiz.korge.input.mouse
import com.soywiz.korge.tween.get
import com.soywiz.korge.tween.tween
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.Stage
import com.soywiz.korge.view.Text
import com.soywiz.korge.view.alpha
import com.soywiz.korge.view.container
import com.soywiz.korge.view.image
import com.soywiz.korge.view.roundRect
import com.soywiz.korge.view.size
import com.soywiz.korge.view.solidRect
import com.soywiz.korge.view.text
import com.soywiz.korge.view.xy
import com.soywiz.korim.bitmap.BmpSlice
import com.soywiz.korim.color.Colors
import com.soywiz.korim.text.TextAlignment
import com.soywiz.korio.async.launchImmediately
import com.soywiz.korma.geom.Point
import com.soywiz.korma.interpolation.Easing
import j4k.candycrush.GameMechanics
import j4k.candycrush.GameSession
import j4k.candycrush.GameStatus
import j4k.candycrush.audio.AudioManager
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.Tile
import j4k.candycrush.model.TileCell
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

/**
 * Construit et anime l'affichage principal du jeu (fond, bandeau supérieur, grille,
 * menu de réglages, écran de fin et interactions).
 */
class GameView(
    private val root: Stage,
    private val session: GameSession,
    private val resources: GameResources,
    private val audio: AudioManager
) {
    private val positionGrid: PositionGrid = createPositionGrid()
    private val candySize: Double = positionGrid.tileSize * CANDY_FILL_RATIO
    private val candyOffset: Double = (positionGrid.tileSize - candySize) / 2.0

    private val boardInputArea: Container
    private val boardContainer: Container
    private val effectsContainer: Container
    private val movesText: Text
    private val objectiveIcons: MutableMap<Tile, Image> = mutableMapOf()
    private val objectiveTexts: MutableMap<Tile, Text> = mutableMapOf()
    private val scoreText: Text
    private val settingsMenu: SettingsMenu
    private val endDialog: EndDialog

    private val candyViews: Array<Array<Image?>> = Array(positionGrid.columns) {
        arrayOfNulls<Image>(positionGrid.rows)
    }

    private var isAnimating: Boolean = false
    private var activeMoveJob: Job? = null
    private var activeGesture: ActiveGesture? = null
    private var multiplierTextView: Text? = null
    private var multiplierFadeJob: Job? = null
    private var debugLettersMode: Boolean = false

    private data class ActiveGesture(
        val startPos: Position,
        val pressX: Double,
        val pressY: Double
    )

    init {
        root.image(resources.background).apply {
            size(VIRTUAL_WIDTH.toDouble(), VIRTUAL_HEIGHT.toDouble())
        }

        // Bandeau supérieur : coups restants puis objectifs à gauche
        var hudCursorX = HUD_LEFT_X
        root.image(resources.movesIcon).apply {
            size(HUD_ICON_SIZE, HUD_ICON_SIZE)
            xy(hudCursorX, HUD_ICON_Y)
        }
        movesText = root.text(
            text = session.movesLeft.toString(),
            textSize = HUD_COUNTER_FONT_SIZE,
            font = resources.smallFont,
            alignment = TextAlignment.TOP_CENTER
        ).apply {
            xy(hudCursorX + HUD_ICON_SIZE / 2.0, HUD_COUNTER_Y)
        }

        for (objective in session.level.objectives) {
            hudCursorX += HUD_ITEM_SPACING
            val sprite = currentSpriteFor(objective.tile)
            if (sprite != null) {
                val icon = root.image(sprite).apply {
                    size(HUD_ICON_SIZE, HUD_ICON_SIZE)
                    xy(hudCursorX, HUD_ICON_Y)
                }
                objectiveIcons[objective.tile] = icon
            }
            val objText = root.text(
                text = session.remainingObjective(objective.tile).toString(),
                textSize = HUD_COUNTER_FONT_SIZE,
                font = resources.smallFont,
                alignment = TextAlignment.TOP_CENTER
            ).apply {
                xy(hudCursorX + HUD_ICON_SIZE / 2.0, HUD_COUNTER_Y)
            }
            objectiveTexts[objective.tile] = objText
        }

        // Score en haut à droite
        scoreText = root.text(
            text = session.score.toString(),
            textSize = SCORE_FONT_SIZE,
            font = resources.largeFont,
            alignment = TextAlignment.TOP_RIGHT
        ).apply {
            xy(SCORE_RIGHT_X, SCORE_Y)
        }

        // Panneau translucide derrière la grille
        val gridWidth = (positionGrid.columns * positionGrid.tileSize).toDouble()
        val gridHeight = (positionGrid.rows * positionGrid.tileSize).toDouble()
        root.roundRect(
            width = gridWidth + BOARD_PANEL_PADDING * 2,
            height = gridHeight + BOARD_PANEL_PADDING * 2,
            rx = BOARD_PANEL_RADIUS,
            fill = Colors.WHITE
        ).apply {
            alpha(BOARD_PANEL_ALPHA)
            xy(positionGrid.x - BOARD_PANEL_PADDING, positionGrid.y - BOARD_PANEL_PADDING)
        }

        boardInputArea = root.container().apply {
            xy(positionGrid.x.toDouble(), positionGrid.y.toDouble())
        }
        boardInputArea.solidRect(gridWidth, gridHeight, Colors.TRANSPARENT_BLACK)

        boardContainer = root.container()
        effectsContainer = root.container()

        settingsMenu = SettingsMenu(
            root = root,
            resources = resources,
            audio = audio,
            scope = root,
            onShuffle = ::shuffleGame,
            onRestart = ::restartGame
        )

        endDialog = EndDialog(
            root = root,
            resources = resources,
            onReplay = ::restartGame,
            onNewGrid = ::shuffleGame
        )

        renderGrid()
        refreshHud()
        installBoardInputHandlers()
        installDebugKeys()
    }

    /**
     * Reconstruit l'affichage des bonbons de la grille d'après l'état actuel du modèle.
     */
    fun renderGrid() {
        boardContainer.removeChildren()
        for (col in 0 until positionGrid.columns) {
            for (row in 0 until positionGrid.rows) {
                candyViews[col][row] = null
            }
        }
        val field = session.level.field
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val tile = field[column, row]
                if (tile.isTile()) {
                    candyViews[column][row] = createCandyImage(tile, column, row)
                }
            }
        }
    }

    /**
     * Met à jour les compteurs de coups, d'objectifs et le score total dans le bandeau supérieur.
     */
    fun refreshHud() {
        movesText.text = session.movesLeft.toString()
        for ((tile, textView) in objectiveTexts) {
            textView.text = session.remainingObjective(tile).toString()
        }
        scoreText.text = session.score.toString()
    }

    /**
     * Recommence le niveau d'origine en interrompant toute animation en cours (EF-31).
     */
    fun restartGame() {
        resetAnimationsAndUiState()
        session.restart()
        renderGrid()
        refreshHud()
    }

    /**
     * Génère une nouvelle grille aléatoire sans alignement et réinitialise la partie (EF-32).
     */
    fun shuffleGame() {
        resetAnimationsAndUiState()
        session.shuffle()
        renderGrid()
        refreshHud()
    }

    private fun resetAnimationsAndUiState() {
        activeMoveJob?.cancel()
        activeMoveJob = null
        multiplierFadeJob?.cancel()
        multiplierFadeJob = null
        multiplierTextView = null
        effectsContainer.removeChildren()
        isAnimating = false
        activeGesture = null
        endDialog.hide()
        settingsMenu.close()
    }

    private fun installBoardInputHandlers() {
        boardInputArea.mouse {
            onDown { info ->
                if (!canInteractWithBoard()) return@onDown
                val pos = info.currentPosStage
                val cell = positionGrid.getField(pos.x.toInt(), pos.y.toInt())
                if (!positionGrid.isOnGrid(cell) || session.level.field[cell].isNotTile()) {
                    activeGesture = null
                    return@onDown
                }
                activeGesture = ActiveGesture(cell, pos.x, pos.y)
            }

            onMoveAnywhere { info ->
                val gesture = activeGesture ?: return@onMoveAnywhere
                if (!canInteractWithBoard()) {
                    activeGesture = null
                    return@onMoveAnywhere
                }
                val pos = info.currentPosStage
                val distance = hypot(pos.x - gesture.pressX, pos.y - gesture.pressY)
                if (distance >= positionGrid.tileSize) {
                    activeGesture = null
                    val target = positionGrid.getField(pos.x.toInt(), pos.y.toInt())
                    handleSwapGesture(gesture.startPos, target)
                }
            }

            onUpAnywhere { info ->
                val gesture = activeGesture ?: return@onUpAnywhere
                activeGesture = null
                if (!canInteractWithBoard()) return@onUpAnywhere
                val pos = info.currentPosStage
                val target = positionGrid.getField(pos.x.toInt(), pos.y.toInt())
                handleSwapGesture(gesture.startPos, target)
            }
        }
    }

    private fun installDebugKeys() {
        root.keys {
            down(Key.P) {
                println(session.level.field.toString())
            }
            down(Key.D) {
                debugLettersMode = !debugLettersMode
                refreshDebugSprites()
            }
            down(Key.S) {
                shuffleGame()
            }
            down(Key.R) {
                restartGame()
            }
        }
    }

    private fun refreshDebugSprites() {
        for ((tile, iconView) in objectiveIcons) {
            currentSpriteFor(tile)?.let { iconView.bitmap = it }
        }
        val field = session.level.field
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val tile = field[column, row]
                val view = candyViews[column][row]
                if (tile.isTile() && view != null) {
                    currentSpriteFor(tile)?.let { view.bitmap = it }
                }
            }
        }
    }

    private fun canInteractWithBoard(): Boolean =
        !isAnimating && !endDialog.isVisible && session.status == GameStatus.PLAYING

    private fun handleSwapGesture(start: Position, end: Position) {
        if (!positionGrid.isOnGrid(start) || !positionGrid.isOnGrid(end)) return
        if (!areNeighbors(start, end)) return
        if (session.level.field[start].isNotTile() || session.level.field[end].isNotTile()) return

        activeMoveJob = root.launchImmediately {
            executeSwapSequence(start, end)
        }
    }

    private suspend fun executeSwapSequence(a: Position, b: Position) {
        if (isAnimating) return
        isAnimating = true
        activeGesture = null
        try {
            val firstWave = session.startMove(a, b)
            if (firstWave == null) {
                animateInvalidSwap(a, b)
                return
            }

            refreshHud()
            animateSwap(a, b)

            var currentWave: GameSession.PendingWave? = firstWave
            var isChainWave = false
            while (currentWave != null) {
                if (isChainWave) {
                    audio.playCombo(currentWave.multiplier)
                }

                val waveScore = session.applyRemoval(currentWave.cells, currentWave.multiplier)
                refreshHud()
                audio.playClear()
                spawnFloatingPoints(waveScore.removedCells, waveScore.points)
                if (waveScore.multiplier > 1) {
                    showMultiplierBanner(waveScore.multiplier)
                }

                animateRemoval(waveScore.removedCells)

                val (dropMoves, insertMoves) = session.applyDropAndFill()
                animateDropsAndInserts(dropMoves, insertMoves)
                if (dropMoves.isNotEmpty() || insertMoves.isNotEmpty()) {
                    audio.playDropGround()
                }

                currentWave = session.findChainWaveMatches(currentWave.multiplier)
                isChainWave = true
            }

            val finalStatus = session.finishMove()
            if (finalStatus != GameStatus.PLAYING) {
                endDialog.show(finalStatus)
            }
        } finally {
            if (activeMoveJob === kotlin.coroutines.coroutineContext[Job]) {
                isAnimating = false
                activeMoveJob = null
            }
        }
    }

    private suspend fun animateInvalidSwap(a: Position, b: Position) {
        val viewA = candyViews[a.column][a.row] ?: return
        val viewB = candyViews[b.column][b.row] ?: return
        val posA = candyPixelTopLeft(a.column, a.row)
        val posB = candyPixelTopLeft(b.column, b.row)

        audio.playWrongMove()
        coroutineScope {
            launch {
                viewA.tween(viewA::x[posB.x], viewA::y[posB.y], time = SWAP_DURATION, easing = Easing.EASE_IN_OUT)
            }
            launch {
                viewB.tween(viewB::x[posA.x], viewB::y[posA.y], time = SWAP_DURATION, easing = Easing.EASE_IN_OUT)
            }
        }
        coroutineScope {
            launch {
                viewA.tween(viewA::x[posA.x], viewA::y[posA.y], time = SWAP_DURATION, easing = Easing.EASE_IN_OUT)
            }
            launch {
                viewB.tween(viewB::x[posB.x], viewB::y[posB.y], time = SWAP_DURATION, easing = Easing.EASE_IN_OUT)
            }
        }
    }

    private suspend fun animateSwap(a: Position, b: Position) {
        val viewA = candyViews[a.column][a.row]
        val viewB = candyViews[b.column][b.row]
        candyViews[a.column][a.row] = viewB
        candyViews[b.column][b.row] = viewA

        val posA = candyPixelTopLeft(a.column, a.row)
        val posB = candyPixelTopLeft(b.column, b.row)
        coroutineScope {
            if (viewA != null) {
                launch {
                    viewA.tween(viewA::x[posB.x], viewA::y[posB.y], time = SWAP_DURATION, easing = Easing.EASE_IN_OUT)
                }
            }
            if (viewB != null) {
                launch {
                    viewB.tween(viewB::x[posA.x], viewB::y[posA.y], time = SWAP_DURATION, easing = Easing.EASE_IN_OUT)
                }
            }
        }
    }

    private suspend fun animateRemoval(cells: List<TileCell>) {
        val viewsToRemove = cells.mapNotNull { cell ->
            val pos = cell.position
            val view = candyViews[pos.column][pos.row]
            candyViews[pos.column][pos.row] = null
            view
        }

        coroutineScope {
            for (view in viewsToRemove) {
                launch {
                    view.tween(
                        view::alpha[0.0],
                        time = REMOVAL_DURATION,
                        easing = Easing.EASE_OUT
                    )
                }
            }
        }
        viewsToRemove.forEach { it.removeFromParent() }
    }

    private suspend fun animateDropsAndInserts(
        dropMoves: List<GameMechanics.Move>,
        insertMoves: List<GameMechanics.InsertMove>
    ) {
        val dropAnimations = dropMoves.mapNotNull { move ->
            val view = candyViews[move.tile.column][move.tile.row] ?: return@mapNotNull null
            candyViews[move.tile.column][move.tile.row] = null
            candyViews[move.target.column][move.target.row] = view
            val targetPixel = candyPixelTopLeft(move.target.column, move.target.row)
            val rowsTraversed = (move.target.row - move.tile.row).coerceAtLeast(1)
            Triple(view, targetPixel, rowsTraversed)
        }

        val insertsByColumn = insertMoves.groupBy { it.target.column }
        val insertAnimations = mutableListOf<Triple<Image, Point, Int>>()
        for ((column, columnInserts) in insertsByColumn) {
            val count = columnInserts.size
            for (insert in columnInserts) {
                val startRow = insert.target.row - count
                val view = createCandyImage(insert.tile, column, startRow).apply {
                    alpha = 0.0
                }
                candyViews[column][insert.target.row] = view
                val targetPixel = candyPixelTopLeft(column, insert.target.row)
                insertAnimations.add(Triple(view, targetPixel, count))
            }
        }

        coroutineScope {
            for ((view, targetPixel, rowsTraversed) in dropAnimations) {
                val duration = (rowsTraversed * DROP_DURATION_PER_ROW).seconds
                launch {
                    view.tween(
                        view::x[targetPixel.x],
                        view::y[targetPixel.y],
                        time = duration,
                        easing = Easing.EASE_IN
                    )
                }
            }
            for ((view, targetPixel, rowsTraversed) in insertAnimations) {
                val duration = (rowsTraversed * DROP_DURATION_PER_ROW).seconds
                launch {
                    view.tween(
                        view::x[targetPixel.x],
                        view::y[targetPixel.y],
                        view::alpha[1.0],
                        time = duration,
                        easing = Easing.EASE_IN
                    )
                }
            }
        }
    }

    private fun spawnFloatingPoints(cells: List<TileCell>, points: Int) {
        if (cells.isEmpty()) return
        val centerX = cells.map {
            positionGrid.getPosition(it.position.column, it.position.row).x + positionGrid.tileSize / 2.0
        }.average()
        val centerY = cells.map {
            positionGrid.getPosition(it.position.column, it.position.row).y + positionGrid.tileSize / 2.0
        }.average()

        val label = effectsContainer.text(
            text = "+$points",
            textSize = FLOATING_POINTS_FONT_SIZE,
            font = resources.smallFont,
            alignment = TextAlignment.MIDDLE_CENTER
        ).apply {
            xy(centerX, centerY)
        }

        root.launchImmediately {
            label.tween(
                label::y[centerY - FLOATING_POINTS_RISE],
                label::alpha[0.0],
                time = FLOATING_POINTS_DURATION,
                easing = Easing.EASE_OUT
            )
            label.removeFromParent()
        }
    }

    private fun showMultiplierBanner(multiplier: Int) {
        multiplierFadeJob?.cancel()
        multiplierTextView?.removeFromParent()

        val banner = effectsContainer.text(
            text = "x$multiplier",
            textSize = MULTIPLIER_FONT_SIZE,
            font = resources.largeFont,
            alignment = TextAlignment.TOP_RIGHT
        ).apply {
            xy(SCORE_RIGHT_X, SCORE_Y + MULTIPLIER_OFFSET_Y)
        }
        multiplierTextView = banner

        multiplierFadeJob = root.launchImmediately {
            banner.tween(
                banner::alpha[0.0],
                time = MULTIPLIER_DURATION,
                easing = Easing.EASE_IN
            )
            banner.removeFromParent()
            if (multiplierTextView === banner) {
                multiplierTextView = null
            }
        }
    }

    private fun currentSpriteFor(tile: Tile): BmpSlice? =
        if (debugLettersMode) resources.debugCandySprites[tile] else resources.candySprites[tile]

    private fun createCandyImage(tile: Tile, column: Int, row: Int): Image {
        val sprite = currentSpriteFor(tile)
            ?: error("Image manquante pour le bonbon $tile")
        val pixel = candyPixelTopLeft(column, row)
        return boardContainer.image(sprite).apply {
            size(candySize, candySize)
            xy(pixel.x, pixel.y)
        }
    }

    private fun candyPixelTopLeft(column: Int, row: Int): Point {
        val origin = positionGrid.getPosition(column, row)
        return Point(origin.x + candyOffset, origin.y + candyOffset)
    }

    private fun areNeighbors(a: Position, b: Position): Boolean =
        abs(a.column - b.column) + abs(a.row - b.row) == 1

    private fun createPositionGrid(): PositionGrid {
        val columns = session.level.field.columnsSize
        val rows = session.level.field.rowSize
        val maxTileWidth = (VIRTUAL_WIDTH - GRID_HORIZONTAL_MARGIN * 2) / columns
        val maxTileHeight = (VIRTUAL_HEIGHT - GRID_TOP_Y - GRID_BOTTOM_MARGIN) / rows
        val tileSize = min(maxTileWidth, maxTileHeight)
        val gridWidth = columns * tileSize
        val gridX = (VIRTUAL_WIDTH - gridWidth) / 2
        return PositionGrid(
            x = gridX,
            y = GRID_TOP_Y,
            columns = columns,
            rows = rows,
            tileSize = tileSize
        )
    }

    companion object {
        const val VIRTUAL_WIDTH = 810
        const val VIRTUAL_HEIGHT = 1440
        const val WINDOW_WIDTH = 540
        const val WINDOW_HEIGHT = 960
        const val WINDOW_TITLE = "Candy Crush"

        private const val GRID_TOP_Y = 250
        private const val GRID_HORIZONTAL_MARGIN = 60
        private const val GRID_BOTTOM_MARGIN = 60
        private const val CANDY_FILL_RATIO = 0.85

        private const val BOARD_PANEL_PADDING = 22.0
        private const val BOARD_PANEL_RADIUS = 38.0
        private const val BOARD_PANEL_ALPHA = 0.7

        private const val HUD_LEFT_X = 110.0
        private const val HUD_ICON_Y = 72.0
        private const val HUD_ICON_SIZE = 68.0
        private const val HUD_ITEM_SPACING = 110.0
        private const val HUD_COUNTER_Y = 142.0
        private const val HUD_COUNTER_FONT_SIZE = 44.0

        private const val SCORE_RIGHT_X = 640.0
        private const val SCORE_Y = 58.0
        private const val SCORE_FONT_SIZE = 72.0

        private const val MULTIPLIER_OFFSET_Y = 78.0
        private const val MULTIPLIER_FONT_SIZE = 64.0
        private val MULTIPLIER_DURATION = 1.5.seconds

        private const val FLOATING_POINTS_FONT_SIZE = 48.0
        private const val FLOATING_POINTS_RISE = 60.0
        private val FLOATING_POINTS_DURATION = 1.0.seconds

        private val SWAP_DURATION = 0.16.seconds
        private val REMOVAL_DURATION = 0.2.seconds
        private const val DROP_DURATION_PER_ROW = 0.25
    }
}
