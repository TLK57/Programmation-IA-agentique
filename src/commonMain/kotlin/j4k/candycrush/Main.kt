package j4k.candycrush

import com.soywiz.korge.Korge
import com.soywiz.korim.color.Colors
import j4k.candycrush.audio.AudioManager
import j4k.candycrush.view.Assets
import j4k.candycrush.view.GameScreen
import j4k.candycrush.view.Layout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/** Point d'entrée du jeu : ouvre la fenêtre portrait « Candy Crush » et lance l'écran de jeu. */
suspend fun main() = Korge(
    title = "Candy Crush",
    width = Layout.WINDOW_WIDTH,
    height = Layout.WINDOW_HEIGHT,
    virtualWidth = Layout.VIRTUAL_WIDTH,
    virtualHeight = Layout.VIRTUAL_HEIGHT,
    bgcolor = Colors.BLACK,
) {
    val scope = CoroutineScope(coroutineContext + SupervisorJob())
    val assets = Assets.load()
    val audio = AudioManager.load(scope)
    GameScreen(this, assets, audio, scope)
}
