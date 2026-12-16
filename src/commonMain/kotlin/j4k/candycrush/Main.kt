package j4k.candycrush

import com.soywiz.korev.Key
import com.soywiz.korge.Korge
import com.soywiz.korge.input.keys
import com.soywiz.korge.view.Stage
import com.soywiz.korge.view.addTo
import com.soywiz.korge.view.container
import com.soywiz.korge.view.image
import com.soywiz.korim.color.Colors
import j4k.candycrush.model.Level
import j4k.candycrush.ui.BoardView
import j4k.candycrush.ui.GameAssets
import j4k.candycrush.ui.GameController
import j4k.candycrush.ui.HudView
import j4k.candycrush.ui.MusicPlayer
import j4k.candycrush.ui.ScreenLayout
import j4k.candycrush.ui.SettingsMenu
import j4k.candycrush.ui.SoundEffects
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlin.coroutines.coroutineContext

/** Point d'entrée du jeu : ouvre la fenêtre en portrait et lance la partie (EF-33). */
suspend fun main() = Korge(
    width = ScreenLayout.WINDOW_WIDTH,
    height = ScreenLayout.WINDOW_HEIGHT,
    virtualWidth = ScreenLayout.VIRTUAL_WIDTH,
    virtualHeight = ScreenLayout.VIRTUAL_HEIGHT,
    title = "Candy Crush",
    bgcolor = Colors.BLACK,
) {
    val assets = GameAssets.load()
    val sounds = SoundEffects.load()
    val session = GameSession(Level.createDefault())
    // Portée indépendante du bloc de démarrage, pour les animations et la musique lancées après celui-ci.
    val scope = CoroutineScope(coroutineContext + SupervisorJob())
    val music = MusicPlayer(scope)

    image(assets.background).apply {
        scaledWidth = ScreenLayout.VIRTUAL_WIDTH.toDouble()
        scaledHeight = ScreenLayout.VIRTUAL_HEIGHT.toDouble()
    }
    val field = session.field
    val board = BoardView(assets, ScreenLayout.positionGrid(field.columnsSize, field.rowSize)).addTo(this)
    val hud = HudView(assets, session).addTo(this)
    val overlay = container()
    val controller = GameController(session, board, hud, sounds, assets, overlay, scope)

    SettingsMenu(
        assets.settings,
        onSoundChange = { sounds.enabled = it },
        onMusicChange = { music.setEnabled(it) },
        onShuffle = controller::newGrid,
        onRestart = controller::restart,
    ).addTo(this)

    controller.start()
    addDebugKeys(session, controller)
}

/** Touches de débogage (EF-39) : `P` affiche la grille, `D` bascule les lettres, `S` mélange, `R` recommence. */
private fun Stage.addDebugKeys(session: GameSession, controller: GameController) {
    keys {
        down(Key.P) { println(session.field) }
        down(Key.D) { controller.toggleLetters() }
        down(Key.S) { controller.newGrid() }
        down(Key.R) { controller.restart() }
    }
}
