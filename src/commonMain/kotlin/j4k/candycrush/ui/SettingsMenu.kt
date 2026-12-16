package j4k.candycrush.ui

import com.soywiz.korge.view.Container
import com.soywiz.korge.view.addTo
import com.soywiz.korge.view.position

/**
 * Menu de réglages (EF-35) : la roue dentée ouvre ou ferme une colonne de 4 boutons placée dessous :
 * sons (activés au départ), musique (coupée au départ), mélanger et recommencer.
 */
class SettingsMenu(
    private val images: SettingsImages,
    private val onSoundChange: (enabled: Boolean) -> Unit,
    private val onMusicChange: (enabled: Boolean) -> Unit,
    onShuffle: () -> Unit,
    onRestart: () -> Unit,
) : Container() {

    private var soundEnabled = true
    private var musicEnabled = false
    private val column = Container()

    private val settingsButton = ImageButton(images.settings, images.settingsHover, size = BUTTON_SIZE) { toggleMenu() }
    private val soundButton = ImageButton(images.soundOn, size = BUTTON_SIZE) { toggleSound() }
    private val musicButton = ImageButton(images.musicOff, size = BUTTON_SIZE) { toggleMusic() }

    init {
        val x = ScreenLayout.VIRTUAL_WIDTH - MARGIN - BUTTON_SIZE / 2
        settingsButton.addTo(this).position(x, FIRST_Y)
        column.addTo(this)
        val buttons = listOf(
            soundButton,
            musicButton,
            ImageButton(images.shuffle, images.shuffleHover, images.shuffleClick, BUTTON_SIZE, onShuffle),
            ImageButton(images.restart, images.restartHover, images.restartClick, BUTTON_SIZE, onRestart),
        )
        buttons.forEachIndexed { index, button ->
            button.addTo(column).position(x, FIRST_Y + (index + 1) * SPACING)
        }
        column.visible = false
    }

    private fun toggleMenu() {
        column.visible = !column.visible
        settingsButton.setNormalImage(if (column.visible) images.settingsOpen else images.settings)
    }

    private fun toggleSound() {
        soundEnabled = !soundEnabled
        soundButton.setNormalImage(if (soundEnabled) images.soundOn else images.soundOff)
        onSoundChange(soundEnabled)
    }

    private fun toggleMusic() {
        musicEnabled = !musicEnabled
        musicButton.setNormalImage(if (musicEnabled) images.musicOn else images.musicOff)
        onMusicChange(musicEnabled)
    }

    private companion object {
        const val BUTTON_SIZE = 84.0
        const val MARGIN = 16.0
        const val FIRST_Y = 58.0
        const val SPACING = 92.0
    }
}
