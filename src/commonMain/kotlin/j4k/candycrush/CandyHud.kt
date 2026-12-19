package j4k.candycrush

import com.soywiz.korge.input.*
import com.soywiz.korge.view.*
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.slice
import j4k.candycrush.model.Tile

/** Construit l'affichage des compteurs, des réglages et de la fin de partie. */
internal class CandyHud(
    private val root: Container,
    private val view: Container,
    private val resources: CandyResources,
    private val onSettingsToggle: (Boolean) -> Unit,
    private val onSoundToggle: () -> Unit,
    private val onMusicToggle: suspend () -> Unit,
    private val onShuffle: () -> Unit,
    private val onRestart: () -> Unit
) {
    private var endScreenPanel: View? = null

    /** Redessine les compteurs et les boutons selon l'état courant. */
    fun render(
        moves: Int,
        score: Int,
        objectives: Map<Tile, Int>,
        objectiveTiles: List<Tile>,
        settingsOpen: Boolean,
        soundEnabled: Boolean,
        musicEnabled: Boolean
    ) {
        view.removeChildren()
        drawCounters(moves, score, objectives, objectiveTiles)
        drawSettingsButton(settingsOpen)
        if (settingsOpen) drawSettings(soundEnabled, musicEnabled)
    }

    /** Affiche la fenêtre de fin si elle n'est pas déjà présente. */
    fun showEndScreen(state: GameState) {
        if (endScreenPanel != null) return
        val panel = root.container()
        endScreenPanel = panel
        panel.image(resources.message)
            .xy(END_PANEL_X, END_PANEL_Y)
            .size(END_PANEL_WIDTH, END_PANEL_HEIGHT)
        val title = if (state == GameState.WON) "Bravo !" else "Perdu !"
        panel.text(title, textSize = END_TITLE_SIZE, font = resources.font)
            .xy(END_TITLE_X, END_TITLE_Y)
        drawEndButton(
            panel,
            REPLAY_BUTTON_X,
            REPLAY_BUTTON_WIDTH,
            "Rejouer",
            REPLAY_LABEL_X,
            END_BUTTON_TEXT_SIZE,
            onRestart
        )
        drawEndButton(
            panel,
            NEW_GRID_BUTTON_X,
            NEW_GRID_BUTTON_WIDTH,
            "Nouvelle grille",
            NEW_GRID_LABEL_X,
            NEW_GRID_TEXT_SIZE,
            onShuffle
        )
    }

    /** Retire la fenêtre de fin lorsqu'une nouvelle partie commence. */
    fun dismissEndScreen() {
        endScreenPanel?.removeFromParent()
        endScreenPanel = null
    }

    private fun drawCounters(
        moves: Int,
        score: Int,
        objectives: Map<Tile, Int>,
        objectiveTiles: List<Tile>
    ) {
        view.image(resources.moves)
            .xy(MOVES_ICON_X, MOVES_ICON_Y)
            .size(MOVES_ICON_SIZE, MOVES_ICON_SIZE)
        view.text(moves.toString(), textSize = HUD_TEXT_SIZE, font = resources.smallFont)
            .xy(MOVES_TEXT_X, MOVES_TEXT_Y)
        objectiveTiles.forEachIndexed { index, tile ->
            val sprite = resources.candyImages[tile] ?: return@forEachIndexed
            view.image(sprite)
                .xy(OBJECTIVE_ICON_X + index * OBJECTIVE_SPACING, OBJECTIVE_ICON_Y)
                .size(OBJECTIVE_ICON_SIZE, OBJECTIVE_ICON_SIZE)
            view.text((objectives[tile] ?: 0).toString(), textSize = HUD_TEXT_SIZE, font = resources.smallFont)
                .xy(OBJECTIVE_TEXT_X + index * OBJECTIVE_SPACING, OBJECTIVE_TEXT_Y)
        }
        view.text("SCORE $score", textSize = SCORE_TEXT_SIZE, font = resources.font)
            .xy(SCORE_TEXT_X, SCORE_TEXT_Y)
    }

    private fun drawSettingsButton(settingsOpen: Boolean) {
        button(resources.settings, resources.settingsHover, resources.settingsClick, SETTINGS_BUTTON_Y)
            .onClick { onSettingsToggle(!settingsOpen) }
    }

    private fun drawSettings(soundEnabled: Boolean, musicEnabled: Boolean) {
        val sound = if (soundEnabled) resources.soundOn else resources.soundOff
        button(sound, sound, sound, SOUND_BUTTON_Y).onClick { onSoundToggle() }

        val music = if (musicEnabled) resources.musicOn else resources.musicOff
        button(music, music, music, MUSIC_BUTTON_Y).onClick { onMusicToggle() }
        button(resources.shuffle, resources.shuffleHover, resources.shuffleClick, SHUFFLE_BUTTON_Y)
            .onClick { onShuffle() }
        button(resources.restart, resources.restartHover, resources.restartClick, RESTART_BUTTON_Y)
            .onClick { onRestart() }
    }

    private fun drawEndButton(
        panel: Container,
        x: Int,
        width: Int,
        label: String,
        labelX: Int,
        textSize: Double,
        action: () -> Unit
    ) {
        panel.image(resources.button)
            .xy(x, END_BUTTON_Y)
            .size(width, END_BUTTON_HEIGHT)
            .onClick { action() }
        panel.text(label, textSize = textSize, font = resources.smallFont)
            .xy(labelX, END_BUTTON_LABEL_Y)
    }

    private fun button(
        texture: Bitmap,
        hoverTexture: Bitmap,
        clickTexture: Bitmap,
        y: Int
    ): Image {
        val image = view.image(texture)
            .xy(SETTINGS_MENU_X, y)
            .size(SETTINGS_BUTTON_SIZE, SETTINGS_BUTTON_SIZE)
        image.onOver { image.bitmap = hoverTexture.slice() }
        image.onOut { image.bitmap = texture.slice() }
        image.onDown { image.bitmap = clickTexture.slice() }
        image.onUp { image.bitmap = hoverTexture.slice() }
        return image
    }

}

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
private const val NEW_GRID_TEXT_SIZE = 29.0
