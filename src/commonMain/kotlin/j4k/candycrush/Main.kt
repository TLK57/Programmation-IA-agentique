package j4k.candycrush

import com.soywiz.korge.Korge
import j4k.candycrush.audio.AudioManager
import j4k.candycrush.model.Level
import j4k.candycrush.view.GameResources
import j4k.candycrush.view.GameView

/**
 * Point d'entrée principal de l'application Candy Crush sous KorGE.
 */
suspend fun main() = Korge(
    width = GameView.WINDOW_WIDTH,
    height = GameView.WINDOW_HEIGHT,
    virtualWidth = GameView.VIRTUAL_WIDTH,
    virtualHeight = GameView.VIRTUAL_HEIGHT,
    title = GameView.WINDOW_TITLE
) {
    val level = Level.defaultLevel()
    val session = GameSession(level)
    val resources = GameResources.load()
    val audio = AudioManager.load()
    GameView(this, session, resources, audio)
}
