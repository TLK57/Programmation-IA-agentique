package j4k.candycrush.view

import com.soywiz.korge.input.onClick
import com.soywiz.korge.input.onDown
import com.soywiz.korge.input.onOut
import com.soywiz.korge.input.onOver
import com.soywiz.korge.input.onUp
import com.soywiz.korge.input.onUpOutside
import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.image
import com.soywiz.korge.view.position
import com.soywiz.korim.bitmap.Bitmap
import com.soywiz.korim.bitmap.slice

/**
 * Gère le bouton roue dentée et le menu déroulant des 4 boutons de réglages
 * (sons, musique, mélanger, recommencer).
 */
class SettingsMenuView(
    private val resources: CandyResources,
    private val audio: AudioController,
    private val onShuffle: () -> Unit,
    private val onRestart: () -> Unit
) : Container() {

    private var menuOpen: Boolean = false
    private val gearButton: Image
    private val menuPanel: Container
    private val soundButton: Image
    private val musicButton: Image
    private val shuffleButton: Image
    private val restartButton: Image

    init {
        gearButton = image(resources.settingsNormal.slice()) {
            scaledWidth = BUTTON_SIZE
            scaledHeight = BUTTON_SIZE
            position(MENU_X, TOP_Y)
        }

        menuPanel = Container().apply {
            visible = false
        }
        addChild(menuPanel)

        soundButton = menuPanel.image(resources.soundOn.slice()) {
            scaledWidth = BUTTON_SIZE
            scaledHeight = BUTTON_SIZE
            position(MENU_X, buttonY(1))
        }

        musicButton = menuPanel.image(resources.musicOff.slice()) {
            scaledWidth = BUTTON_SIZE
            scaledHeight = BUTTON_SIZE
            position(MENU_X, buttonY(2))
        }

        shuffleButton = menuPanel.image(resources.shuffleNormal.slice()) {
            scaledWidth = BUTTON_SIZE
            scaledHeight = BUTTON_SIZE
            position(MENU_X, buttonY(3))
        }

        restartButton = menuPanel.image(resources.restartNormal.slice()) {
            scaledWidth = BUTTON_SIZE
            scaledHeight = BUTTON_SIZE
            position(MENU_X, buttonY(4))
        }

        wireInteractions()
        refreshToggleImages()
    }

    /** Ferme le menu de réglages s'il est ouvert. */
    fun closeMenu() {
        if (menuOpen) {
            menuOpen = false
            menuPanel.visible = false
            gearButton.bitmap = resources.settingsNormal.slice()
        }
    }

    private fun toggleMenu() {
        menuOpen = !menuOpen
        menuPanel.visible = menuOpen
        gearButton.bitmap = if (menuOpen) {
            resources.settingsOn.slice()
        } else {
            resources.settingsNormal.slice()
        }
    }

    private fun refreshToggleImages() {
        soundButton.bitmap = if (audio.soundEnabled) {
            resources.soundOn.slice()
        } else {
            resources.soundOff.slice()
        }
        musicButton.bitmap = if (audio.musicEnabled) {
            resources.musicOn.slice()
        } else {
            resources.musicOff.slice()
        }
    }

    private fun wireInteractions() {
        gearButton.onOver {
            if (!menuOpen) gearButton.bitmap = resources.settingsHover.slice()
        }
        gearButton.onOut {
            gearButton.bitmap = if (menuOpen) resources.settingsOn.slice() else resources.settingsNormal.slice()
        }
        gearButton.onClick {
            toggleMenu()
        }

        soundButton.onClick {
            audio.toggleSound()
            refreshToggleImages()
        }

        musicButton.onClick {
            audio.toggleMusic()
            refreshToggleImages()
        }

        bindActionButton(
            button = shuffleButton,
            normal = resources.shuffleNormal,
            hover = resources.shuffleHover,
            click = resources.shuffleClick,
            action = {
                closeMenu()
                onShuffle()
            }
        )

        bindActionButton(
            button = restartButton,
            normal = resources.restartNormal,
            hover = resources.restartHover,
            click = resources.restartClick,
            action = {
                closeMenu()
                onRestart()
            }
        )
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

        button.onOver {
            hovered = true
            if (!pressed) button.bitmap = hover.slice()
        }
        button.onOut {
            hovered = false
            if (!pressed) button.bitmap = normal.slice()
        }
        button.onDown {
            pressed = true
            button.bitmap = click.slice()
        }
        button.onUp {
            if (pressed) {
                pressed = false
                button.bitmap = if (hovered) hover.slice() else normal.slice()
            }
        }
        button.onUpOutside {
            pressed = false
            button.bitmap = normal.slice()
        }
        button.onClick {
            action()
        }
    }

    private fun buttonY(indexFromTop: Int): Double =
        TOP_Y + indexFromTop * (BUTTON_SIZE + BUTTON_SPACING)

    companion object {
        const val BUTTON_SIZE = 76.0
        const val BUTTON_SPACING = 12.0
        const val MENU_X = 716.0
        const val TOP_Y = 18.0
    }
}
