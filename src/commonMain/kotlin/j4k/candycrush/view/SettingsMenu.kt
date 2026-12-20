package j4k.candycrush.view

import com.soywiz.korge.input.mouse
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.container
import com.soywiz.korge.view.image
import com.soywiz.korge.view.size
import com.soywiz.korge.view.xy
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.slice
import j4k.candycrush.audio.AudioManager
import kotlinx.coroutines.CoroutineScope

/**
 * Gère le bouton de roue dentée et le menu déroulant de réglages (sons, musique, mélanger, recommencer).
 */
class SettingsMenu(
    root: Container,
    private val resources: GameResources,
    private val audio: AudioManager,
    private val scope: CoroutineScope,
    private val onShuffle: () -> Unit,
    private val onRestart: () -> Unit
) {
    private val gearButton: Image
    private val menuColumn: Container
    private val soundButton: Image
    private val musicButton: Image

    private var isOpen: Boolean = false
    private var isGearHovered: Boolean = false

    init {
        val rightColumnX = GameView.VIRTUAL_WIDTH - BUTTON_SIZE - MARGIN

        gearButton = root.image(resources.settingsNormal).apply {
            size(BUTTON_SIZE, BUTTON_SIZE)
            xy(rightColumnX, MARGIN)
        }

        menuColumn = root.container().apply {
            xy(rightColumnX, MARGIN + BUTTON_SPACING)
            visible = false
        }

        soundButton = menuColumn.image(currentSoundBitmap()).apply {
            size(BUTTON_SIZE, BUTTON_SIZE)
            xy(0.0, 0.0)
        }
        musicButton = menuColumn.image(currentMusicBitmap()).apply {
            size(BUTTON_SIZE, BUTTON_SIZE)
            xy(0.0, BUTTON_SPACING)
        }
        val shuffleButton = menuColumn.image(resources.shuffleNormal).apply {
            size(BUTTON_SIZE, BUTTON_SIZE)
            xy(0.0, BUTTON_SPACING * 2)
        }
        val restartButton = menuColumn.image(resources.restartNormal).apply {
            size(BUTTON_SIZE, BUTTON_SIZE)
            xy(0.0, BUTTON_SPACING * 3)
        }

        bindGearEvents()
        bindToggleButton(soundButton, ::currentSoundBitmap) {
            audio.setSoundEnabled(!audio.soundEnabled)
        }
        bindToggleButton(musicButton, ::currentMusicBitmap) {
            audio.setMusicEnabled(!audio.musicEnabled, scope)
        }
        bindActionButton(
            button = shuffleButton,
            normal = resources.shuffleNormal,
            hover = resources.shuffleHover,
            click = resources.shuffleClick
        ) {
            close()
            onShuffle()
        }
        bindActionButton(
            button = restartButton,
            normal = resources.restartNormal,
            hover = resources.restartHover,
            click = resources.restartClick
        ) {
            close()
            onRestart()
        }
    }

    /**
     * Ferme le menu de réglages et met à jour l'icône de la roue dentée.
     */
    fun close() {
        isOpen = false
        menuColumn.visible = false
        updateGearAppearance()
    }

    private fun bindGearEvents() {
        gearButton.mouse {
            onOver {
                isGearHovered = true
                updateGearAppearance()
            }
            onOut {
                isGearHovered = false
                updateGearAppearance()
            }
            onClick {
                it.stopPropagation()
                isOpen = !isOpen
                menuColumn.visible = isOpen
                updateGearAppearance()
            }
        }
    }

    private fun bindToggleButton(
        button: Image,
        bitmapForState: () -> Bitmap,
        onToggle: () -> Unit
    ) {
        button.mouse {
            onClick {
                it.stopPropagation()
                onToggle()
                button.bitmap = bitmapForState().slice()
            }
        }
    }

    private fun bindActionButton(
        button: Image,
        normal: Bitmap,
        hover: Bitmap,
        click: Bitmap,
        action: () -> Unit
    ) {
        var hovered = false
        var pressed = false
        fun refresh() {
            val chosen = when {
                pressed -> click
                hovered -> hover
                else -> normal
            }
            button.bitmap = chosen.slice()
        }
        button.mouse {
            onOver {
                hovered = true
                refresh()
            }
            onOut {
                hovered = false
                pressed = false
                refresh()
            }
            onDown {
                it.stopPropagation()
                pressed = true
                refresh()
            }
            onUp {
                pressed = false
                refresh()
            }
            onClick {
                it.stopPropagation()
                pressed = false
                refresh()
                action()
            }
        }
    }

    private fun updateGearAppearance() {
        val bitmap = when {
            isOpen -> resources.settingsOn
            isGearHovered -> resources.settingsHover
            else -> resources.settingsNormal
        }
        gearButton.bitmap = bitmap.slice()
    }

    private fun currentSoundBitmap(): Bitmap =
        if (audio.soundEnabled) resources.soundOn else resources.soundOff

    private fun currentMusicBitmap(): Bitmap =
        if (audio.musicEnabled) resources.musicOn else resources.musicOff

    companion object {
        private const val BUTTON_SIZE = 92.0
        private const val MARGIN = 22.0
        private const val BUTTON_SPACING = 104.0
    }
}
