package j4k.candycrush.view

import com.soywiz.korge.view.Container
import com.soywiz.korge.view.addTo
import com.soywiz.korge.view.container
import com.soywiz.korge.view.position
import com.soywiz.korim.bitmap.Bitmap
import j4k.candycrush.audio.AudioManager

/**
 * La roue dentée et sa colonne de 4 boutons (sons, musique, mélanger, recommencer), ouverte ou fermée
 * à chaque clic sur la roue (EF-35).
 */
class SettingsMenu(
    parent: Container,
    private val assets: Assets,
    private val audio: AudioManager,
    onShuffle: () -> Unit,
    onRestart: () -> Unit,
) {
    private val root: Container = parent.container()
    private val column: Container = root.container()
    private val settingsButton: ImageButton
    private val soundButton: ImageButton
    private val musicButton: ImageButton

    init {
        settingsButton = button(0, "settings", assets.guiImageOrNull("settings_hover"), null) { toggle() }
        settingsButton.addTo(root)
        soundButton = button(1, soundImageName(), null, null) { toggleSound() }
        musicButton = button(2, musicImageName(), null, null) { toggleMusic() }
        button(3, "shuffle", assets.guiImageOrNull("shuffle_hover"), assets.guiImageOrNull("shuffle_click"), onShuffle)
        button(4, "restart", assets.guiImageOrNull("restart_hover"), assets.guiImageOrNull("restart_click"), onRestart)
        column.visible = false
    }

    /** Vrai si la colonne de boutons est affichée. */
    val isOpen: Boolean get() = column.visible

    /** Ouvre ou ferme la colonne de boutons. */
    fun toggle() {
        column.visible = !column.visible
        settingsButton.setNormalImage(assets.guiImage(if (isOpen) "settings_on" else "settings"))
    }

    private fun toggleSound() {
        audio.toggleSound()
        soundButton.setNormalImage(assets.guiImage(soundImageName()))
    }

    private fun toggleMusic() {
        audio.toggleMusic()
        musicButton.setNormalImage(assets.guiImage(musicImageName()))
    }

    private fun soundImageName(): String = if (audio.soundEnabled) "sound_on" else "sound_off"

    private fun musicImageName(): String = if (audio.musicEnabled) "music_on" else "music_off"

    private fun button(
        slot: Int,
        name: String,
        hover: Bitmap?,
        pressed: Bitmap?,
        onPress: () -> Unit,
    ): ImageButton {
        val button = ImageButton(assets.guiImage(name), hover, pressed, Layout.MENU_BUTTON_SIZE, onPress)
        button.addTo(column)
        button.position(Layout.MENU_X, Layout.MENU_TOP + slot * Layout.MENU_SPACING)
        return button
    }
}
